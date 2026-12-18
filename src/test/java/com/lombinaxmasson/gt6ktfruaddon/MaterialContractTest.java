package com.lombinaxmasson.gt6ktfruaddon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import gregtech.api.addon.material.MaterialDeclaration;
import gregtech.api.addon.material.MaterialRegistrar;
import gregtech.api.addon.material.PrefixDeclaration;
import gregtech.api.material.MaterialKey;
import gregtech.api.material.form.FormKey;
import com.lombinaxmasson.gt6ktfruaddon.content.Materials;

class MaterialContractTest {
    @Test
    void aMetalAlreadyBindsItsMoltenPhase() {
        for (var material : Declarations.materials()) {
            assertFalse(material.has(MaterialDeclaration.Feature.METAL)
                    && material.has(MaterialDeclaration.Feature.LIQUID), material.name());
        }
    }

    @Test
    void materialsBuildAndHaveUniqueNames() {
        assertFalse(Declarations.materials().isEmpty(), "no materials declared");
        Set<String> seen = new TreeSet<>();
        List<String> duplicates = new ArrayList<>();
        for (MaterialDeclaration material : Declarations.materials()) {
            if (!seen.add(material.name())) duplicates.add(material.name());
        }
        assertEquals(List.of(), duplicates);
    }

    @Test
    void theMaterialListIsBuiltOnceWhicheverInstanceAsks() {
        assertSame(new Materials().materials(), new Materials().materials());
    }

    @Test
    void declaresRequiredPolymerFormsThroughTheMaterialRegistrar() {
        List<String> requests = new ArrayList<>();
        MaterialRegistrar registrar = (MaterialRegistrar) Proxy.newProxyInstance(MaterialRegistrar.class.getClassLoader(),
                new Class<?>[] {MaterialRegistrar.class}, (self, method, args) -> {
                    if (method.isDefault()) return InvocationHandler.invokeDefault(self, method, args);
                    if (method.getName().equals("registerForm")) {
                        requests.add(((MaterialKey) args[0]).name() + "/" + ((FormKey) args[1]).name());
                    }
                    return self;
                });
        new Materials().materialInfo(registrar);
        assertEquals(List.of("SiliconeRubber/plate", "SiliconeRubber/foil", "SBR/plate", "SBR/foil",
                "PEEK/plate", "PEEK/foil", "Polycarbonate/plate"), requests);
    }

    @Test
    void prefixesHaveUniqueNames() {
        Set<String> seen = new TreeSet<>();
        List<String> duplicates = new ArrayList<>();
        for (PrefixDeclaration prefix : Declarations.prefixes()) {
            if (!seen.add(prefix.name())) duplicates.add(prefix.name());
        }
        assertEquals(List.of(), duplicates);
    }
}
