package com.lombinaxmasson.gt6ktfruaddon;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.platform.EnergyAccess;
import gregtech.api.addon.platform.FluidAccess;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.addon.platform.MachineInventoryAccess;
import gregtech.api.addon.platform.MachinePanel;
import gregtech.api.energy.EnergyType;

/**
 * The part of a machine that energy, progress and state code touches, for tests on the plain JVM. A
 * call to anything else throws, so a test fails loudly when the code under test reaches further than
 * the test thought. Items and fluids are not here: a plain JVM cannot create stacks.
 */
final class FakeMachine {
    /** Stored energy in the main buffer. */
    long energy;
    /** Capacity of the main buffer. */
    long capacity = 1_000_000;
    /** Auxiliary buffers by energy type name. */
    final Map<String, Long> auxiliary = new HashMap<>();
    /** What {@code state()} holds. */
    final Map<String, Long> longs = new HashMap<>();
    /** Every {@code consume} call, as "type:amount", the main buffer as "main:amount". */
    final List<String> consumed = new ArrayList<>();
    /** The last value given to {@code setProgress(float)}, or -1 before any. */
    float progress = -1;
    /** The last value given to {@code working(boolean)}, or null before any. */
    Boolean working;

    final Map<String, String> strings = new HashMap<>();
    int stateWrites;
    final MachineBehaviorContext context;

    FakeMachine() {
        BehaviorState state = proxy(BehaviorState.class, (self, method, args) -> switch (method.getName()) {
            case "getLong" -> longs.getOrDefault((String) args[0], 0L);
            case "setLong" -> {
                stateWrites++;
                longs.put((String) args[0], (Long) args[1]);
                yield null;
            }
            case "getInt" -> longs.getOrDefault((String) args[0], 0L).intValue();
            case "setInt" -> { stateWrites++; longs.put((String) args[0], ((Integer)args[1]).longValue()); yield null; }
            case "getString" -> strings.getOrDefault((String) args[0], "");
            case "setString" -> { stateWrites++; strings.put((String) args[0], (String)args[1]); yield null; }
            default -> throw new UnsupportedOperationException("state." + method.getName());
        });
        EnergyAccess energyAccess = proxy(EnergyAccess.class, (self, method, args) -> switch (method.getName()) {
            case "mainStored" -> energy;
            case "mainCapacity" -> capacity;
            case "setMainCapacity" -> {
                capacity = (Long) args[0];
                yield null;
            }
            case "generateMain" -> {
                long stored = Math.max(0, Math.min((Long) args[0], capacity - energy));
                energy += stored;
                yield stored;
            }
            case "consumeMain" -> {
                long amount = (Long) args[0];
                consumed.add("main:" + amount);
                if (amount > energy) yield false;
                energy -= amount;
                yield true;
            }
            case "auxiliaryStored" -> auxiliary.getOrDefault(((EnergyType) args[0]).name(), 0L);
            case "consumeAuxiliary" -> {
                String type = ((EnergyType) args[0]).name();
                long amount = (Long) args[1];
                consumed.add(type + ":" + amount);
                long have = auxiliary.getOrDefault(type, 0L);
                if (amount > have) yield false;
                auxiliary.put(type, have - amount);
                yield true;
            }
            default -> throw new UnsupportedOperationException("energy." + method.getName());
        });
        MachinePanel panel = proxy(MachinePanel.class, (self, method, args) -> switch (method.getName()) {
            case "setProgress" -> {
                progress = (Float) args[0];
                yield null;
            }
            case "progress" -> progress;
            case "working" -> {
                working = (Boolean) args[0];
                yield null;
            }
            default -> throw new UnsupportedOperationException("panel." + method.getName());
        });
        MachineInventoryAccess inventory = proxy(MachineInventoryAccess.class, FakeMachine::unsupported);
        FluidAccess fluids = proxy(FluidAccess.class, FakeMachine::unsupported);
        context = proxy(MachineBehaviorContext.class, (self, method, args) -> {
            switch (method.getName()) {
                case "energy":
                    return energyAccess;
                case "panel":
                    return panel;
                case "inventory":
                    return inventory;
                case "fluids":
                    return fluids;
                case "state":
                    return state;
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });
    }

    private static Object unsupported(Object self, Method method, Object[] args) {
        throw new UnsupportedOperationException(method.getName());
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (self, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "toString" -> "fake " + type.getSimpleName();
                    case "hashCode" -> System.identityHashCode(self);
                    default -> self == args[0];
                };
            }
            return handler.invoke(self, method, args);
        });
    }
}
