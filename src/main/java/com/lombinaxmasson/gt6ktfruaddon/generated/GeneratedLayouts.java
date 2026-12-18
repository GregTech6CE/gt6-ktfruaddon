/*
 * GENERATED FILE - DO NOT EDIT. 勿手改。
 * Upstream: https://github.com/kuzuanpa/kTFRUAddon @ 37c60c5986164187a542ad2d4d09c3420e8434ff
 * GT6CE: 4187ac55d274bef9554e8fc441062f4e18120919
 * Generate from repository root: python tools/generate_layouts.py
 * Adaptations: none in this file.
 */
package com.lombinaxmasson.gt6ktfruaddon.generated;

import java.util.List;

import gregtech.api.multiblock.CellMatch;
import gregtech.api.addon.machine.LayoutPart;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.multiblock.StructureRole;
import com.lombinaxmasson.gt6ktfruaddon.core.layout.LayerLayout;

/**
 * Layouts transcribed from this repo's kTFRUAddon checkout.
 * An expandable layer is included once.
 * Compute cells accept all compute parts and any source wall fallback.
 */
public final class GeneratedLayouts {
    private GeneratedLayouts() {}

    public static void addLayouts(List<StructureLayout> layouts) {
        layouts.add(optical_microscope());
        layouts.add(electron_microscope());
        layouts.add(wireless_compute_controller());
        layouts.add(wireless_compute_controller_large());
        layouts.add(wireless_compute_controller_huge());
        layouts.add(biology_compute_t1());
        layouts.add(biology_compute_t2());
        layouts.add(biology_compute_t3());
        layouts.add(biology_compute_t4());
        layouts.add(quantum_compute_t1());
        layouts.add(quantum_compute_t2());
        layouts.add(quantum_compute_t3());
        layouts.add(quantum_compute_t4());
        layouts.add(quantum_compute_center());
        layouts.add(spacetime_compute_t1());
        layouts.add(spacetime_compute_t2());
        layouts.add(wireless_battery_inductive());
        layouts.add(wireless_battery_quantum());
        layouts.add(fusion_tokamak_exp());
        layouts.add(fusion_tokamak_t1());
        layouts.add(laser_fusion_experimental());
        layouts.add(laser_fusion_industrial());
        layouts.add(catalytic_reactor_ev());
        layouts.add(catalytic_reactor_iv());
        layouts.add(quantum_gold_chamber());
        layouts.add(quantum_observation_tower());
        layouts.add(microgravity_crystal_growth());
        layouts.add(centrifugal_microgravity());
        layouts.add(ai_flow_control());
        layouts.add(ai_fill_planning());
        layouts.add(ai_pattern_recognition());
        layouts.add(quantum_state_analysis_station());
        layouts.add(early_research_assembler());
        layouts.add(subquantum_structure_analysis_station());
        layouts.add(subquantum_interferometer());
        layouts.add(quark_coupler());
        layouts.add(quantum_organic_production_unit());
        layouts.add(quantum_communication_relay());
    }

    public static void addParts(List<LayoutPart> parts) {
        parts.add(LayoutPart.builder("ai_compute_frame", "Tungstensteel").hardness(12.0F).build());
        parts.add(LayoutPart.builder("ai_high_bandwidth_memory_bank", "Tungstensteel").hardness(12.0F).build());
        parts.add(LayoutPart.builder("ai_packing_planner", "Tungstensteel").hardness(12.0F).build());
        parts.add(LayoutPart.builder("ai_recognition_matrix", "Tungstensteel").hardness(12.0F).build());
        parts.add(LayoutPart.builder("ai_routing_matrix", "Tungstensteel").hardness(12.0F).build());
        parts.add(LayoutPart.builder("biology_cortex_frame", "Trinaquadalloy").hardness(10.0F).build());
        parts.add(LayoutPart.builder("biology_cortex_matrix", "Graphene").hardness(8.0F).build());
        parts.add(LayoutPart.builder("biology_culture_casing", "StainlessSteel").hardness(6.0F).build());
        parts.add(LayoutPart.builder("biology_culture_vat", "StainlessSteel").hardness(6.0F).build());
        parts.add(LayoutPart.builder("biology_genomic_storage_array", "Graphene").hardness(8.0F).build());
        parts.add(LayoutPart.builder("biology_neural_scaffold", "Chromium").hardness(7.0F).build());
        parts.add(LayoutPart.builder("biology_perfusion_bus", "Chromium").hardness(7.0F).build());
        parts.add(LayoutPart.builder("biology_synapse_router", "Trinaquadalloy").hardness(10.0F).build());
        parts.add(LayoutPart.builder("catalytic_reactor_catalyst_bed", "Titanium").hardness(8.0F).build());
        parts.add(LayoutPart.builder("catalytic_reactor_energy_port", "StainlessSteel").hardness(8.0F).build());
        parts.add(LayoutPart.builder("catalytic_reactor_io_port", "StainlessSteel").hardness(8.0F).build());
        parts.add(LayoutPart.builder("causality_horizon_frame", "Trinaquadalloy").hardness(16.0F).build());
        parts.add(LayoutPart.builder("causality_observation_spire", "Trinaquadalloy").hardness(17.0F).build());
        parts.add(LayoutPart.builder("causality_ring_segment", "Trinaquadalloy").hardness(16.0F).build());
        parts.add(LayoutPart.builder("chronal_coupling_relay", "Trinaquadalloy").hardness(17.0F).build());
        parts.add(LayoutPart.builder("chronal_lattice", "Naquadria").hardness(13.0F).build());
        parts.add(LayoutPart.builder("counter_rotating_mass_ring", "StainlessSteel").hardness(10.0F).build());
        parts.add(LayoutPart.builder("deep_coherence_containment_wall", "Trinaquadalloy").hardness(12.0F).build());
        parts.add(LayoutPart.builder("distributed_quantum_readout_relay", "Naquadria").hardness(11.0F).build());
        parts.add(LayoutPart.builder("entanglement_channel_module", "Platinum").hardness(10.0F).build());
        parts.add(LayoutPart.builder("entanglement_exchange_relay", "Naquadria").hardness(10.0F).build());
        parts.add(LayoutPart.builder("fault_tolerant_correction_plane", "Trinaquadalloy").hardness(12.0F).build());
        parts.add(LayoutPart.builder("gravitic_stabilizer_anchor", "Trinaquadalloy").hardness(18.0F).build());
        parts.add(LayoutPart.builder("gyro_stabilization_anchor", "Tungstensteel").hardness(12.0F).build());
        parts.add(LayoutPart.builder("high_shield_laminated_wall", "Lead").hardness(10.0F).build());
        parts.add(LayoutPart.builder("laser_fusion_focusing_array", "Tungstensteel").hardness(12.0F).build());
        parts.add(LayoutPart.builder("laser_fusion_neutron_product_collector", "Lead").hardness(8.0F).build());
        parts.add(LayoutPart.builder("laser_fusion_pulse_storage_module", "Osmium").hardness(15.0F).build());
        parts.add(LayoutPart.builder("laser_fusion_target_injector", "Titanium").hardness(10.0F).build());
        parts.add(LayoutPart.builder("phase_stabilizer_pylon", "Naquadria").hardness(14.0F).build());
        parts.add(LayoutPart.builder("quantum_bit_lattice", "Naquadah").hardness(8.0F).build());
        parts.add(LayoutPart.builder("quantum_coherence_chamber_wall", "StainlessSteel").hardness(7.0F).build());
        parts.add(LayoutPart.builder("quantum_coherence_chamber_wall_31111", "Iridium").hardness(12.0F).build());
        parts.add(LayoutPart.builder("quantum_cryogenic_manifold", "StainlessSteel").hardness(7.0F).build());
        parts.add(LayoutPart.builder("quantum_gold_drive_module", "Naquadria").hardness(15.0F).build());
        parts.add(LayoutPart.builder("quantum_gold_lattice_stabilizer", "Naquadria").hardness(15.0F).build());
        parts.add(LayoutPart.builder("quantum_interconnect_bridge", "Naquadah").hardness(10.0F).build());
        parts.add(LayoutPart.builder("quantum_interconnect_node", "Naquadria").hardness(11.0F).build());
        parts.add(LayoutPart.builder("quantum_interweave_surface", "Naquadria").hardness(10.0F).build());
        parts.add(LayoutPart.builder("quantum_phase_isolation_frame", "Naquadria").hardness(9.0F).build());
        parts.add(LayoutPart.builder("quantum_readout_bus", "Naquadah").hardness(8.0F).build());
        parts.add(LayoutPart.builder("quantum_readout_coil", "Platinum").hardness(10.0F).build());
        parts.add(LayoutPart.builder("quantum_readout_spine", "Naquadah").hardness(9.0F).build());
        parts.add(LayoutPart.builder("quantum_stabilization_substrate", "Platinum").hardness(10.0F).build());
        parts.add(LayoutPart.builder("room_energy_and_status_port", "StainlessSteel").hardness(8.0F).build());
        parts.add(LayoutPart.builder("sealed_access_hatch", "Titanium").hardness(8.0F).build());
        parts.add(LayoutPart.builder("spacetime_constraint_frame", "Naquadria").hardness(13.0F).build());
        parts.add(LayoutPart.builder("spacetime_phase_conduit", "Naquadria").hardness(13.0F).build());
        parts.add(LayoutPart.builder("spacetime_simulation_core", "Naquadria").hardness(14.0F).build());
        parts.add(LayoutPart.builder("stabilized_quantum_lattice_core", "Naquadria").hardness(9.0F).build());
        parts.add(LayoutPart.builder("structure_glass", "Aluminium").hardness(4.0F).build());
        parts.add(LayoutPart.builder("tokamak_coolant_pump", "Osmium").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_magnetic_coil_exp", "Copper").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_magnetic_coil_t1", "Copper").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_magnetic_conductor_exp", "Titanium").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_magnetic_conductor_t1", "Titanium").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_magnetic_wall_exp", "StainlessSteel").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_magnetic_wall_t1", "StainlessSteel").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_neutron_heator", "Nickel").hardness(6.0F).build());
        parts.add(LayoutPart.builder("tokamak_plasma_pipe", "Chromium").hardness(6.0F).build());
        parts.add(LayoutPart.builder("topological_constraint_frame", "Naquadria").hardness(10.0F).build());
        parts.add(LayoutPart.builder("vacuum_plasma_pump", "Osmium").hardness(6.0F).build());
        parts.add(LayoutPart.builder("zero_point_compute_core", "Trinaquadalloy").hardness(18.0F).build());
        parts.add(LayoutPart.builder("quark_phase_coil", "Trinaquadalloy").hardness(16.0F).build());
        parts.add(LayoutPart.builder("subquantum_anchor_layer", "Trinaquadalloy").hardness(18.0F).build());
    }

    /** tile/multiblock/research/OpticalMicroscope.java offset 0,0,0. */
    public static StructureLayout optical_microscope() {
        return LayerLayout.build("optical_microscope", 0, 0, 0, new String[][] {
            new String[] {" C", "CC"},
            new String[] {"GG", "CC"},
            new String[] {"CC", "CC"},
        },
                LayerLayout.part('C', "tank_wall", StructureRole.ITEM_FLUID_ENERGY_INPUT),
                LayerLayout.block('G', "minecraft:glass", StructureRole.CASING)
        );
    }

    /** tile/multiblock/research/ElectronMicroscope.java offset -2,-1,0. */
    public static StructureLayout electron_microscope() {
        return LayerLayout.build("electron_microscope", -2, -1, 0, new String[][] {
            new String[] {"CCC", "CGC", "CCC", "CSC", "CCC"},
            new String[] {"SSS", "SCS", " CC", " G ", "SSS"},
            new String[] {" G ", "CGC", "CCC", " G ", "CGC"},
        },
                LayerLayout.part('C', "tank_wall", StructureRole.ITEM_FLUID_ENERGY_INPUT),
                LayerLayout.part('S', "titanium_wall", StructureRole.ITEM_FLUID_ENERGY_INPUT),
                LayerLayout.block('G', "minecraft:glass", StructureRole.CASING)
        );
    }

    /** tile/computerCluster/controller/ControllerWireless.java offset -1,0,0. */
    public static StructureLayout wireless_compute_controller() {
        return LayerLayout.build("wireless_compute_controller", -1, 0, 0, new String[][] {
            new String[] {"WWW", "WWW", "WWW"},
            new String[] {"WWN", "W N", "WWN"},
            new String[] {"WWW", "WWW", "WWW"},
        },
                LayerLayout.part('W', "tank_wall", StructureRole.CASING),
                LayerLayout.oneOf('N', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("tank_wall"))
        );
    }

    /** tile/computerCluster/controller/ControllerWirelessLarge.java offset -2,0,0. */
    public static StructureLayout wireless_compute_controller_large() {
        return LayerLayout.build("wireless_compute_controller_large", -2, 0, 0, new String[][] {
            new String[] {"WWWWW", "WGGGW", "WWGWW", "WGGGW", "WWWWW"},
            new String[] {"WWWWN", "N   N", "NW WN", "N   N", "WWWWN"},
            new String[] {"WWWWW", "WGGGW", "WWGWW", "WGGGW", "WWWWW"},
        },
                LayerLayout.part('W', "tank_wall", StructureRole.CASING),
                LayerLayout.part('G', "structure_glass", StructureRole.CASING),
                LayerLayout.oneOf('N', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("tank_wall"))
        );
    }

    /** tile/computerCluster/controller/ControllerWirelessHuge.java offset -3,0,0. */
    public static StructureLayout wireless_compute_controller_huge() {
        return LayerLayout.build("wireless_compute_controller_huge", -3, 0, 0, new String[][] {
            new String[] {"WWWWWWW", "WWGWGWW", "WGGGGGW", "WWGGGWW", "WGGGGGW", "WWGWGWW", "WWWWWWW"},
            new String[] {"WNNWNNW", "NW W WN", "N     N", "WW W WW", "N     N", "NW W WN", "WNNWNNW"},
            new String[] {"WWWWWWW", "WWGWGWW", "WGGGGGW", "WWGGGWW", "WGGGGGW", "WWGWGWW", "WWWWWWW"},
        },
                LayerLayout.part('W', "tank_wall", StructureRole.CASING),
                LayerLayout.part('G', "structure_glass", StructureRole.CASING),
                LayerLayout.oneOf('N', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("tank_wall"))
        );
    }

    /** tile/computerCluster/controller/BiologyComputeControllerT1.java offset -2,0,0. */
    public static StructureLayout biology_compute_t1() {
        return LayerLayout.build("biology_compute_t1", -2, 0, 0, new String[][] {
            new String[] {"WWWWW", "W A W", "WWWWW"},
            new String[] {"W N W", "W A W", "W K W"},
            new String[] {"W N W", "W A W", "WWWWW"},
            new String[] {"WWWWW", "WNNNW", "WWWWW"},
        },
                LayerLayout.part('W', "biology_culture_casing", StructureRole.ENERGY_INPUT),
                LayerLayout.part('N', "biology_culture_vat", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/BiologyComputeControllerT2.java offset -3,0,0. */
    public static StructureLayout biology_compute_t2() {
        return LayerLayout.build("biology_compute_t2", -3, 0, 0, new String[][] {
            new String[] {"WWWWWWW", "WW   WW", "W     W", "WW   WW", "WWWWWWW"},
            new String[] {"WNN NNW", "N A A N", "N A A N", "N K K N", "WNN NNW"},
            new String[] {"WNW WNW", "N A A N", "W A A W", "N A A N", "WNW WNW"},
            new String[] {"WNW WNW", "N A A N", "W A A W", "N A A N", "WNW WNW"},
            new String[] {"WNN NNW", "N A A N", "N A A N", "N N N N", "WNN NNW"},
            new String[] {"WWWWWWW", "WNNNNNW", "WNNNNNW", "WNNNNNW", "WWWWWWW"},
        },
                LayerLayout.part('W', "biology_neural_scaffold", StructureRole.ENERGY_INPUT),
                LayerLayout.part('N', "biology_perfusion_bus", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/BiologyComputeControllerT3.java offset -2,0,0. */
    public static StructureLayout biology_compute_t3() {
        return LayerLayout.build("biology_compute_t3", -2, 0, 0, new String[][] {
            new String[] {"WWWWWWWWW", "WW     WW", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"WNNW WNNW", "N A   A N", "N A A A N", "N K A K N", "WNNW WNNW"},
            new String[] {"WNNW WNNW", "N A   A N", "W A A A W", "N A   A N", "WNNW WNNW"},
            new String[] {"WNW   WNW", "N A   A N", "W A A A W", "N A   A N", "WNW   WNW"},
            new String[] {"WNNW WNNW", "N A   A N", "W A A A W", "N A   A N", "WNNW WNNW"},
            new String[] {"WNNW WNNW", "N K   K N", "N A A A N", "N N A N N", "WNNW WNNW"},
            new String[] {"WWWWWWWWW", "WNNNNNNNW", "WNNNNNNNW", "WNNNNNNNW", "WWWWWWWWW"},
        },
                LayerLayout.part('W', "biology_cortex_matrix", StructureRole.ENERGY_INPUT),
                LayerLayout.part('N', "biology_genomic_storage_array", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/BiologyComputeControllerT4.java offset -2,0,0. */
    public static StructureLayout biology_compute_t4() {
        return LayerLayout.build("biology_compute_t4", -2, 0, 0, new String[][] {
            new String[] {"WWWWWWWWWWW", "WWW     WWW", "WW       WW", "W         W", "WWWWWWWWWWW"},
            new String[] {"WNNNW WNNNW", "N A     A N", "N A AAA A N", "N K AAA K N", "WNNNW WNNNW"},
            new String[] {"WNWNW WNWNW", "N A     A N", "W A AAA A W", "N A AAA A N", "WNWNW WNWNW"},
            new String[] {"WNWNW WNWNW", "N A     A N", "W A AAA A W", "N A AAA A N", "WNWNW WNWNW"},
            new String[] {"WNWNW WNWNW", "N A     A N", "W A AAA A W", "N A AAA A N", "WNWNW WNWNW"},
            new String[] {"WNWNW WNWNW", "N A     A N", "W A AAA A W", "N A AAA A N", "WNWNW WNWNW"},
            new String[] {"WNNNW WNNNW", "N K     K N", "N K AAA K N", "N N AAA N N", "WNNNW WNNNW"},
            new String[] {"WWWWWWWWWWW", "WNNNNNNNNNW", "WNNNNNNNNNW", "WNNNNNNNNNW", "WWWWWWWWWWW"},
        },
                LayerLayout.part('W', "biology_cortex_frame", StructureRole.ENERGY_INPUT),
                LayerLayout.part('N', "biology_synapse_router", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/QuantumComputeControllerT1.java offset -3,0,0. */
    public static StructureLayout quantum_compute_t1() {
        return LayerLayout.build("quantum_compute_t1", -3, 0, 0, new String[][] {
            new String[] {"  WWW  ", " WWWWW ", "WW   WW", "WW   WW", "WW   WW", " WWWWW ", "  WWW  "},
            new String[] {"  WLW  ", " W   W ", "W     W", "W  Q  W", "W  K  W", " W   W ", "  WRW  "},
            new String[] {"  WWW  ", " W A W ", "WW A WW", "W AQA W", "WW A WW", " W A W ", "  WWW  "},
            new String[] {"  WLW  ", " W   W ", "W     W", "W  Q  W", "W     W", " W   W ", "  WRW  "},
            new String[] {"  WWW  ", " WWWWW ", "WW   WW", "WW Q WW", "WW   WW", " WWWWW ", "  WWW  "},
        },
                LayerLayout.part('W', "quantum_coherence_chamber_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('Q', "quantum_bit_lattice", StructureRole.CASING),
                LayerLayout.part('L', "quantum_cryogenic_manifold", StructureRole.CASING),
                LayerLayout.part('R', "quantum_readout_bus", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/QuantumComputeControllerT2.java offset -4,0,0. */
    public static StructureLayout quantum_compute_t2() {
        return LayerLayout.build("quantum_compute_t2", -4, 0, 0, new String[][] {
            new String[] {"   WWW   ", " WWWWWWW ", " WW   WW ", "WW     WW", "WW     WW", "WW     WW", " WW   WW ", " WWWWWWW ", "   WWW   "},
            new String[] {"   WQW   ", " WW   WW ", " W     W ", "W       W", "W K   K W", "W       W", " W     W ", " WW   WW ", "   WQW   "},
            new String[] {"   WRW   ", " W A A W ", "W A   A W", "R   Q   R", "W A   A W", "R   Q   R", "W A   A W", " W A A W ", "   WRW   "},
            new String[] {"   WRW   ", " W A A W ", "R A   A R", "W   QA  W", "W  QQQ  W", "W   QA  W", "R A   A R", " W A A W ", "   WRW   "},
            new String[] {"   WRW   ", " W A A W ", "W A   A W", "R   Q   R", "W A   A W", "R   Q   R", "W A   A W", " W A A W ", "   WRW   "},
            new String[] {"   WQW   ", " WW   WW ", " W     W ", "W       W", "W       W", "W       W", " W     W ", " WW   WW ", "   WQW   "},
            new String[] {"   WWW   ", " WWWWWWW ", " WW   WW ", "WW     WW", "WW     WW", "WW     WW", " WW   WW ", " WWWWWWW ", "   WWW   "},
        },
                LayerLayout.part('W', "quantum_phase_isolation_frame", StructureRole.ENERGY_INPUT),
                LayerLayout.part('Q', "stabilized_quantum_lattice_core", StructureRole.CASING),
                LayerLayout.part('R', "quantum_readout_spine", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/QuantumComputeControllerT3.java offset -5,0,0. */
    public static StructureLayout quantum_compute_t3() {
        return LayerLayout.build("quantum_compute_t3", -5, 0, 0, new String[][] {
            new String[] {"    WWW    ", "  WWWWWWW  ", " WWW   WWW ", " WW     WW ", "WW       WW", "WW       WW", "WW       WW", " WW     WW ", " WWW   WWW ", "  WWWWWWW  ", "    WWW    "},
            new String[] {"    WQW    ", "  WW   WW  ", " WW     WW ", " W       W ", "W K     K W", "W         W", "W K       W", " W       W ", " WW     WW ", "  WW   WW  ", "    WQW    "},
            new String[] {"    WTW    ", "  W A A W  ", " W A   A W ", "W A  T  A W", "T   Q Q   T", "W A  Q  A W", "T   Q Q   T", "W A  T  A W", " W A   A W ", "  W A A W  ", "    WTW    "},
            new String[] {"    WTW    ", "  W A A W  ", " T A   A T ", "W A  E  A W", "T  E Q E  T", "W A QQQ A W", "T  E Q E  T", "W A  E  A W", " T A   A T ", "  W A A W  ", "    WTW    "},
            new String[] {"    WTW    ", "  T A A T  ", " W A   A W ", "T A  E  A T", "W  E Q E  W", "T A QQQ A T", "W  E Q E  W", "T A  E  A T", " W A   A W ", "  T A A T  ", "    WTW    "},
            new String[] {"    WTW    ", "  W A A W  ", " T A   A T ", "W A  E  A W", "T  E Q E  T", "W A QQQ A W", "T  E Q E  T", "W A  E  A W", " T A   A T ", "  W A A W  ", "    WTW    "},
            new String[] {"    WTW    ", "  W A A W  ", " W A   A W ", "W A  T  A W", "T   Q Q   T", "W A  Q  A W", "T   Q Q   T", "W A  T  A W", " W A   A W ", "  W A A W  ", "    WTW    "},
            new String[] {"    WQW    ", "  WW   WW  ", " WW     WW ", " W       W ", "W         W", "W         W", "W         W", " W       W ", " WW     WW ", "  WW   WW  ", "    WQW    "},
            new String[] {"    WWW    ", "  WWWWWWW  ", " WWW   WWW ", " WW     WW ", "WW       WW", "WW       WW", "WW       WW", " WW     WW ", " WWW   WWW ", "  WWWWWWW  ", "    WWW    "},
        },
                LayerLayout.part('W', "topological_constraint_frame", StructureRole.ENERGY_INPUT),
                LayerLayout.part('T', "quantum_interweave_surface", StructureRole.CASING),
                LayerLayout.part('E', "entanglement_exchange_relay", StructureRole.CASING),
                LayerLayout.part('Q', "quantum_interconnect_bridge", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/QuantumComputeControllerT4.java offset -6,0,0. */
    public static StructureLayout quantum_compute_t4() {
        return LayerLayout.build("quantum_compute_t4", -6, 0, 0, new String[][] {
            new String[] {"      WWW      ", "   WWWWWWWWW   ", "  WWW     WWW  ", " WWW       WWW ", " WW         WW ", "WW           WW", "WW           WW", "WW           WW", " WW         WW ", " WWW       WWW ", "  WWW     WWW  ", "   WWWWWWWWW   ", "      WWW      "},
            new String[] {"      WQW      ", "   WW     WW   ", "  W         W  ", " W           W ", "W K         K W", "W             W", "W             W", "W K           W", "W             W", " W           W ", "  W         W  ", "   WW     WW   ", "      WQW      "},
            new String[] {"      WUW      ", "   W A A A W   ", "  W A     A W  ", " W A       A W ", "U A    F    A U", "W A   Q Q   A W", "U    Q   Q    U", "W A   Q Q   A W", "U A    F    A U", " W A       A W ", "  W A     A W  ", "   W A A A W   ", "      WUW      "},
            new String[] {"      WUW      ", "   W A A A W   ", "  U A     A U  ", " W A   F   A W ", "U A  F Q F  A U", " W A Q   Q A W ", "U   Q Q Q Q   U", " W A Q   Q A W ", "U A  F Q F  A U", " W A   F   A W ", "  U A     A U  ", "   W A A A W   ", "      WUW      "},
            new String[] {"      WUW      ", "   U A A A U   ", "  W A     A W  ", " U A   F   A U ", "W A  F Q F  A W", " U A Q   Q A U ", "W  Q QQQQQ Q  W", " U A Q   Q A U ", "W A  F Q F  A W", " U A   F   A U ", "  W A     A W  ", "   U A A A U   ", "      WUW      "},
            new String[] {"      WUW      ", "   W A A A W   ", "  U A     A U  ", " W A   F   A W ", "U A  F Q F  A U", " W A Q   Q A W ", "U   Q QQQ Q   U", " W A Q   Q A W ", "U A  F Q F  A U", " W A   F   A W ", "  U A     A U  ", "   W A A A W   ", "      WUW      "},
            new String[] {"      WUW      ", "   U A A A U   ", "  W A     A W  ", " U A   F   A U ", "W A  F Q F  A W", " U A Q   Q A U ", "W  Q QQQQQ Q  W", " U A Q   Q A U ", "W A  F Q F  A W", " U A   F   A U ", "  W A     A W  ", "   U A A A U   ", "      WUW      "},
            new String[] {"      WUW      ", "   W A A A W   ", "  U A     A U  ", " W A   F   A W ", "U A  F Q F  A U", " W A Q   Q A W ", "U   Q Q Q Q   U", " W A Q   Q A W ", "U A  F Q F  A U", " W A   F   A W ", "  U A     A U  ", "   W A A A W   ", "      WUW      "},
            new String[] {"      WUW      ", "   W A A A W   ", "  W A     A W  ", " W A       A W ", "U A    F    A U", "W A   Q Q   A W", "U    Q   Q    U", "W A   Q Q   A W", "U A    F    A U", " W A       A W ", "  W A     A W  ", "   W A A A W   ", "      WUW      "},
            new String[] {"      WQW      ", "   WW     WW   ", "  W         W  ", " W           W ", "W             W", "W             W", "W             W", "W             W", "W             W", " W           W ", "  W         W  ", "   WW     WW   ", "      WQW      "},
            new String[] {"      WWW      ", "   WWWWWWWWW   ", "  WWW     WWW  ", " WWW       WWW ", " WW         WW ", "WW           WW", "WW           WW", "WW           WW", " WW         WW ", " WWW       WWW ", "  WWW     WWW  ", "   WWWWWWWWW   ", "      WWW      "},
        },
                LayerLayout.part('W', "deep_coherence_containment_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('U', "quantum_interconnect_node", StructureRole.CASING),
                LayerLayout.part('F', "fault_tolerant_correction_plane", StructureRole.CASING),
                LayerLayout.part('Q', "distributed_quantum_readout_relay", StructureRole.CASING),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/QuantumComputeCenterController.java offset -3,0,0. */
    public static StructureLayout quantum_compute_center() {
        return LayerLayout.build("quantum_compute_center", -3, 0, 0, new String[][] {
            new String[] {"WWWWWWW", "WGGGGGW", "WGGGGGW", "WGGGGGW", "WGGGGGW", "WGGGGGW", "WWWWWWW"},
            new String[] {"WNNWNNW", "NW   WN", "N     N", "W     W", "N     N", "NW   WN", "WNNWNNW"},
            new String[] {"WWWWWWW", "WGGGGGW", "WGGGGGW", "WGGGGGW", "WGGGGGW", "WGGGGGW", "WWWWWWW"},
        },
                LayerLayout.part('W', "tank_wall", StructureRole.CASING),
                LayerLayout.part('G', "structure_glass", StructureRole.CASING),
                LayerLayout.oneOf('N', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("tank_wall"))
        );
    }

    /** tile/computerCluster/controller/SpacetimeComputeControllerT1.java offset -16,0,0. */
    public static StructureLayout spacetime_compute_t1() {
        return LayerLayout.build("spacetime_compute_t1", -16, 0, 0, new String[][] {
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "           FFFFFFFFFFF           ", "                                 ", "                                 ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "                                 ", "                                 ", "           FFFFFFFFFFF           ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "           FFFFFFFFFFF           ", "                                 ", "                                 ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "                                 ", "                                 ", "           FFFFFFFFFFF           ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "           FFFFFFFFFFF           ", "                                 ", "                                 ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "        F               F        ", "                                 ", "                                 ", "           FFFFFFFFFFF           ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "        FFFFFFFFFFFFFFFFF        ", "                                 ", "                                 ", "     F                     F     ", "     F     PPPPPPPPPPP     F     ", "     F                     F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F                     F     ", "     F     PPPPPPPPPPP     F     ", "     F                     F     ", "                                 ", "                                 ", "        FFFFFFFFFFFFFFFFF        ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "        FFFFFFFFFFFFFFFFF        ", "                                 ", "                                 ", "     F                     F     ", "     F     PPPPPPPPPPP     F     ", "     F                     F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F                     F     ", "     F     PPPPPPPPPPP     F     ", "     F                     F     ", "                                 ", "                                 ", "        FFFFFFFFFFFFFFFFF        ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "        FFFFFFFFFFFFFFFFF        ", "                                 ", "                                 ", "     F                     F     ", "     F     PPPPPPPPPPP     F     ", "     F                     F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F   P             P   F     ", "     F                     F     ", "     F     PPPPPPPPPPP     F     ", "     F                     F     ", "                                 ", "                                 ", "        FFFFFFFFFFFFFFFFF        ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 ", "  F                           F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F                           F  ", "                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 ", "  F                           F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F                           F  ", "                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 ", "  F                           F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P   AAAAAAAAAAA   P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F                           F  ", "                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F              E              F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F                             F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F  EP  L LAAAAAAAAAAAL L  PE  F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F                             F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F              E              F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F              E              F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F                             F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F  EP  L LAAAAAAAAAAAL L  PE  F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F                             F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F              E              F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F              E              F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F                             F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F  EP  L LAAAAAAAAAAAL L  PE  F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F                             F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F              E              F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F              S              F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F                             F ", " F   P                     P   F ", " F   P  K       L       K  P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F  SP  L LAAAAAAAAAAAL L  PS  F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P  K       L       K  P   F ", " F   P                     P   F ", " F                             F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F              S              F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", " F                             F ", " F  P                       P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P           C           P  F ", " F  P           L           P  F ", " F  P      CAAAAAAAAAC      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P   LCLAAAAAAAAAAALCL   P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      CAAAAAAAAAC      P  F ", " F  P           L           P  F ", " F  P           C           P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P                       P  F ", " F                             F ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", " F                             F ", " F  P                       P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P           C           P  F ", " F  P           L           P  F ", " F  P      CAAAAAAAAAC      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P   LCLAAAAAAAAAAALCL   P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      CAAAAAAAAAC      P  F ", " F  P           L           P  F ", " F  P           C           P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P                       P  F ", " F                             F ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", " F                             F ", " F  P                       P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P           C           P  F ", " F  P           L           P  F ", " F  P      CAAAAAAAAAC      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P   LCLAAAAAAAAAAALCL   P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      CAAAAAAAAAC      P  F ", " F  P           L           P  F ", " F  P           C           P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P                       P  F ", " F                             F ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", " F                             F ", " F  P                       P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P        C  L  C        P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P     CAAAAAAAAAAAC     P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P   L LAAAAAAAAAAAL L   P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P     CAAAAAAAAAAAC     P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P        C  L  C        P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P                       P  F ", " F                             F ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", " F                             F ", " F  P                       P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P        C  L  C        P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P     CAAAAAAAAAAAC     P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P   L LAAAAAAAAAAAL L   P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P     CAAAAAAAAAAAC     P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P        C  L  C        P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P                       P  F ", " F                             F ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", " F                             F ", " F  P                       P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P        C  L  C        P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P     CAAAAAAAAAAAC     P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P   L LAAAAAAAAAAAL L   P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P     CAAAAAAAAAAAC     P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P      AAAAAAAAAAA      P  F ", " F  P        C  L  C        P  F ", " F  P                       P  F ", " F  P           L           P  F ", " F  P                       P  F ", " F  P                       P  F ", " F                             F ", " F    PPPPPPPPPPPPPPPPPPPPP    F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F                             F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F              P              F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   PP L LAAAAAAAAAAAL L PP   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F              P              F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F                             F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F                             F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F              P              F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   PP L LAAAAAAAAAAAL L PP   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F              P              F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F                             F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F                             F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F              P              F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   PP L LAAAAAAAAAAAL L PP   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P     AAAAAAAAAAA     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F   P          L          P   F ", " F   P                     P   F ", " F              P              F ", " F     PPPPPPPPPPPPPPPPPPP     F ", " F                             F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F                             F ", " F                             F ", " F      PPPPPPPPPPPPPPPPP      F ", " F                             F ", " F    P                   P    F ", " F    P                   P    F ", " F    P                   P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P                   P    F ", " F    P                   P    F ", " F    P                   P    F ", " F                             F ", " F      PPPPPPPPPPPPPPPPP      F ", " F                             F ", " F                             F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F                             F ", " F                             F ", " F      PPPPPPPPPPPPPPPPP      F ", " F                             F ", " F    P                   P    F ", " F    P                   P    F ", " F    P                   P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P                   P    F ", " F    P                   P    F ", " F    P                   P    F ", " F                             F ", " F      PPPPPPPPPPPPPPPPP      F ", " F                             F ", " F                             F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 ", "                                 ", " F                             F ", " F                             F ", " F      PPPPPPPPPPPPPPPPP      F ", " F                             F ", " F    P                   P    F ", " F    P                   P    F ", " F    P                   P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P    AAAAAAAAAAA    P    F ", " F    P                   P    F ", " F    P                   P    F ", " F    P                   P    F ", " F                             F ", " F      PPPPPPPPPPPPPPPPP      F ", " F                             F ", " F                             F ", "                                 ", "                                 ", "    FFFFFFFFFFFFFFFFFFFFFFFFF    ", "                                 "},
            new String[] {"                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 ", "  F                           F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F                           F  ", "                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 ", "  F                           F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F                           F  ", "                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 ", "  F                           F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F    P                 P    F  ", "  F                           F  ", "  F      PPPPPPPPPPPPPPP      F  ", "  F                           F  ", "  F                           F  ", "                                 ", "                                 ", "     FFFFFFFFFFFFFFFFFFFFFFF     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       FFFFFFFFFFFFFFFFFFF       ", "                                 ", "                                 ", "    F                       F    ", "    F                       F    ", "    F      PPPPPPPPPPP      F    ", "    F                       F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F                       F    ", "    F      PPPPPPPPPPP      F    ", "    F                       F    ", "    F                       F    ", "                                 ", "                                 ", "       FFFFFFFFFFFFFFFFFFF       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       FFFFFFFFFFFFFFFFFFF       ", "                                 ", "                                 ", "    F                       F    ", "    F                       F    ", "    F      PPPPPPPPPPP      F    ", "    F                       F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F    P             P    F    ", "    F                       F    ", "    F      PPPPPPPPPPP      F    ", "    F                       F    ", "    F                       F    ", "                                 ", "                                 ", "       FFFFFFFFFFFFFFFFFFF       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          FFFFFFFFFFFFF          ", "                                 ", "                                 ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "                                 ", "                                 ", "          FFFFFFFFFFFFF          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          FFFFFFFFFFFFF          ", "                                 ", "                                 ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "       F                 F       ", "                                 ", "                                 ", "          FFFFFFFFFFFFF          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "             FFFFFFF             ", "                                 ", "                                 ", "          F           F          ", "          F           F          ", "          F           F          ", "          F           F          ", "          F           F          ", "          F           F          ", "          F           F          ", "                                 ", "                                 ", "             FFFFFFF             ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
        },
                LayerLayout.part('F', "spacetime_constraint_frame", StructureRole.ENERGY_INPUT),
                LayerLayout.part('P', "spacetime_phase_conduit", StructureRole.CASING),
                LayerLayout.part('L', "chronal_lattice", StructureRole.CASING),
                LayerLayout.part('C', "spacetime_simulation_core", StructureRole.CASING),
                LayerLayout.part('S', "phase_stabilizer_pylon", StructureRole.CASING),
                LayerLayout.part('E', "spacetime_constraint_frame", StructureRole.ENERGY_INPUT),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/computerCluster/controller/SpacetimeComputeControllerT2.java offset -16,0,0. */
    public static StructureLayout spacetime_compute_t2() {
        return LayerLayout.build("spacetime_compute_t2", -16, 0, 0, new String[][] {
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H              E              H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " HG E R                   R E  H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H              E              H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H              E              H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " HG E R                   R E  H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H              E              H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H              E              H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " HG E R                   R E  H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H              E              H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H              E              H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " HG E R                   R E  H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H              E              H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H              E              H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " HG E R                   R E  H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H    R                   R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H              E              H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                O                ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R           E           R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H OR E L  AAAAAAAAAAA  L E RO H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R           E           R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                O                ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                O                ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R           E           R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H OR E L  AAAAAAAAAAA  L E RO H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R           E           R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                O                ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                O                ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R           E           R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H OR E L  AAAAAAAAAAA  L E RO H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R           E           R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                O                ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                O                ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R           E           R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H OR E L  AAAAAAAAAAA  L E RO H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R           E           R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                O                ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R                       R  H ", " H  R  K                 K  R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AZAAAAAAAZA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R   L  AAAAAAAAAAA  L   R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AZAAAAAAAZA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R  K                 K  R  H ", " H  R                       R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H        R           R        H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H        R           R        H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H        R           R        H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H        R           R        H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H        R           R        H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H        R           R        H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H        R           R        H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H        R           R        H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H                             H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAZAAAAAZAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAZAAAAAZAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H                             H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H                             H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAZAAAAAZAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAZAAAAAZAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H                             H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H                             H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAZAAAAAZAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAZAAAAAZAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H                             H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H                             H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAZAAAAAZAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAZAAAAAZAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R                         R H ", " H R                         R H ", " H                             H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", " H                             H ", " H R                         R H ", " H R        K       K        R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R      L           L      R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       ZAAAAAAAAAZ       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R    L  AAAAAAAAAAA  L    R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R       ZAAAAAAAAAZ       R H ", " H R       AAAAAAAAAAA       R H ", " H R       AAAAAAAAAAA       R H ", " H R      L           L      R H ", " H R                         R H ", " H R            L            R H ", " H R                         R H ", " H R        K       K        R H ", " H R                         R H ", " H                             H ", "     RRRRRRRRRRRRRRRRRRRRRRR     ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R                       R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R   L  AAAAAAAAAAA  L   R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R                       R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R                       R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R   L  AAAAAAAAAAA  L   R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R                       R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R                       R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R   L  AAAAAAAAAAA  L   R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R                       R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R                       R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L           L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R   L  AAAAAAAAAAA  L   R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L           L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R                       R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", " H                             H ", " H  R                       R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R     L     Z     L     R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R K    AAAAAAAAAAA    K R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R   L ZAAAAAAAAAAAZ L   R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R K    AAAAAAAAAAA    K R  H ", " H  R      AAAAAAAAAAA      R  H ", " H  R     L     Z     L     R  H ", " H  R                       R  H ", " H  R           L           R  H ", " H  R                       R  H ", " H  R                       R  H ", " H                             H ", " H    RRRRRRRRRRRRRRRRRRRRR    H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                G                ", "                                 ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H   R    L           L    R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " HG  R  L  AAAAAAAAAAA  L  R  GH ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R    L           L    R   H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", "                                 ", "                G                ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                G                ", "                                 ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H   R    L           L    R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " HG  R  L  AAAAAAAAAAA  L  R  GH ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R    L           L    R   H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", "                                 ", "                G                ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                G                ", "                                 ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H   R    L           L    R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " HG  R  L  AAAAAAAAAAA  L  R  GH ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R    L           L    R   H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", "                                 ", "                G                ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                G                ", "                                 ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H   R    L           L    R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " HG  R  L  AAAAAAAAAAA  L  R  GH ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R    L           L    R   H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", "                                 ", "                G                ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                G                ", "                                 ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H   R    L           L    R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " HG  R  L  AAAAAAAAAAA  L  R  GH ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R     AAAAAAAAAAA     R   H ", " H   R    L           L    R   H ", " H   R                     R   H ", " H   R          L          R   H ", " H   R                     R   H ", " H                             H ", " H     RRRRRRRRRRRRRRRRRRR     H ", " H                             H ", "                                 ", "                G                ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H                             H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R         L         R    H ", " H    R                   R    H ", " H    R   L           L   R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R L  AAAAAAAAAAA  L R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R   L           L   R    H ", " H    R                   R    H ", " H    R         L         R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H                             H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H                             H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R         L         R    H ", " H    R                   R    H ", " H    R   L           L   R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R L  AAAAAAAAAAA  L R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R   L           L   R    H ", " H    R                   R    H ", " H    R         L         R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H                             H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H                             H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R         L         R    H ", " H    R                   R    H ", " H    R   L           L   R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R L  AAAAAAAAAAA  L R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R   L           L   R    H ", " H    R                   R    H ", " H    R         L         R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H                             H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H                             H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R         L         R    H ", " H    R                   R    H ", " H    R   L           L   R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R L  AAAAAAAAAAA  L R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R   L           L   R    H ", " H    R                   R    H ", " H    R         L         R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H                             H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 ", "                                 ", " H                             H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H    R         L         R    H ", " H    R                   R    H ", " H    R   L           L   R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R L  AAAAAAAAAAA  L R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R    AAAAAAAAAAA    R    H ", " H    R   L           L   R    H ", " H    R                   R    H ", " H    R         L         R    H ", " H                             H ", " H      RRRRRRRRRRRRRRRRR      H ", " H                             H ", " H                             H ", "                                 ", "                                 ", "    HHHHHHHHHHHHHHHHHHHHHHHHH    ", "                                 "},
            new String[] {"                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 ", "  H                           H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H                           H  ", "                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 ", "  H                           H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H                           H  ", "                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 ", "  H                           H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H                           H  ", "                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 ", "  H                           H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H                           H  ", "                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 ", "  H                           H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R   AAAAAAAAAAA   R    H  ", "  H    R                 R    H  ", "  H    R                 R    H  ", "  H                           H  ", "  H      RRRRRRRRRRRRRRR      H  ", "  H                           H  ", "  H                           H  ", "                                 ", "                                 ", "     HHHHHHHHHHHHHHHHHHHHHHH     ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "    H                       H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H    R             R    H    ", "    H                       H    ", "    H      RRRRRRRRRRR      H    ", "    H                       H    ", "    H                       H    ", "                                 ", "                                 ", "       HHHHHHHHHHHHHHHHHHH       ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "       H                 H       ", "                                 ", "                                 ", "          HHHHHHHHHHHHH          ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
            new String[] {"                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "          H           H          ", "                                 ", "                                 ", "             HHHHHHH             ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 ", "                                 "},
        },
                LayerLayout.part('H', "causality_horizon_frame", StructureRole.ENERGY_INPUT),
                LayerLayout.part('R', "causality_ring_segment", StructureRole.CASING),
                LayerLayout.part('Z', "zero_point_compute_core", StructureRole.CASING),
                LayerLayout.part('G', "gravitic_stabilizer_anchor", StructureRole.CASING),
                LayerLayout.part('O', "causality_observation_spire", StructureRole.CASING),
                LayerLayout.part('L', "chronal_coupling_relay", StructureRole.CASING),
                LayerLayout.part('E', "causality_horizon_frame", StructureRole.ENERGY_INPUT),
                LayerLayout.oneOf('K', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy")),
                LayerLayout.air('A')
        );
    }

    /** tile/multiblock/energy/storage/WirelessBatteryInductive.java offset 0,0,0. */
    public static StructureLayout wireless_battery_inductive() {
        return LayerLayout.build("wireless_battery_inductive", 0, 0, 0, new String[][] {
            new String[] {"TTTT", "TCCT", "TCCT", "TTTT"},
            new String[] {"TTTT", "TCCT", "TCCT", "TTTT"},
            new String[] {"OOOO", "OCCO", "OCCO", "OOOO"},
            new String[] {"OOOO", "OCCO", "OCCO", "OOOO"},
            new String[] {"OOOO", "OCCO", "OCCO", "OOOO"},
            new String[] {"WWWW", "WBBW", "WBBW", "WWWW"},
            new String[] {"WWWW", "WBBW", "WBBW", "WWWW"},
        },
                LayerLayout.part('T', "magnetic_conductor", StructureRole.CASING),
                LayerLayout.part('W', "titanium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('C', "magnetic_conductor", StructureRole.CASING),
                LayerLayout.part('O', "large_niobium_titanium_coil", StructureRole.CASING),
                LayerLayout.part('B', "battery_cabin", StructureRole.CASING)
        );
    }

    /** tile/multiblock/energy/storage/WirelessBatteryQuantum.java offset 0,0,0. */
    public static StructureLayout wireless_battery_quantum() {
        return LayerLayout.build("wireless_battery_quantum", 0, 0, 0, new String[][] {
            new String[] {"XWWSS", "WSSSS", "SSSSS", "SSSSS", "SSSSS"},
            new String[] {"SSSSS", "SSSSS", "SSSSS", "SSSSS", "SSSSS"},
            new String[] {},
            new String[] {},
            new String[] {},
            new String[] {"SSSSS", "SSSSS", "SSSSS", "SSSSS", "SSSSS"},
        },
                LayerLayout.controller('X'),
                LayerLayout.part('W', "titanium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('S', "titanium_wall", StructureRole.CASING),
                LayerLayout.part('P', "entanglement_channel_module", StructureRole.CASING),
                LayerLayout.part('R', "quantum_readout_coil", StructureRole.CASING)
        );
    }

    /** tile/multiblock/machine/FusionReactorTokamakExp.java offset -8,0,0. */
    public static StructureLayout fusion_tokamak_exp() {
        return LayerLayout.build("fusion_tokamak_exp", -8, 0, 0, new String[][] {
            new String[] {"         C        ", "         C        ", "         C        ", "    C    C    C   ", "AAA  C   C   C    ", "FFFFFFC  C  C     ", "AAA    C C C      ", "HW      C C       ", " CCCCCCC   CCCCCCC", "HW      C C       ", "AAA    C C C      ", "FFFFFFC  C  C     ", "AAA  C   C   C    ", "    C    C    C   ", "         C        ", "         C        ", "         C        "},
            new String[] {"         B        ", "                  ", "        DDD       ", "    B DDDDDDD B   ", "     DDDDDDDDD    ", "AAA DDDD   DDDD   ", "    DDD  C  DDD   ", "WW DDD  CCC  DDD  ", "HB DDD CC CC DDD B", "WW DDD  CCC  DDD  ", "    DDD  C  DDD   ", "AAA DDDD   DDDD   ", "     DDDDDDDDD    ", "    B DDDDDDD B   ", "        DDD       ", "                  ", "         B        "},
            new String[] {"         B        ", "        DDD       ", "      DD   DD     ", "    BD       DB   ", "    D         D   ", "   D    DDD    D  ", "   D   D C D   D  ", "GGD   D CCC D   D ", "FBD   DCC CCD   DB", "GGD   D CCC D   D ", "   D   D C D   D  ", "   D    DDD    D  ", "    D         D   ", "    BD       DB   ", "      DD   DD     ", "        DDD       ", "         B        "},
            new String[] {"         B        ", "        DDD       ", "      DD   DD     ", "    BD       DB   ", "    D         D   ", "   D    DDD    D  ", "   D   D C D   D  ", "  D   D CCC D   D ", "GBD   DCC CCD   DB", "  D   D CCC D   D ", "   D   D C D   D  ", "   D    DDD    D  ", "    D         D   ", "    BD       DB   ", "      DD   DD     ", "        DDD       ", "         B        "},
            new String[] {"         B        ", "        DDD       ", "      DD   DD     ", "    BD       DB   ", "    D         D   ", "   D    DDD    D  ", "   D   D C D   D  ", "  D   D CCC D   D ", " BD   DCC CCD   DB", "  D   D CCC D   D ", "   D   D C D   D  ", "   D    DDD    D  ", "    D         D   ", "    BD       DB   ", "      DD   DD     ", "        DDD       ", "         B        "},
            new String[] {"         B        ", "                  ", "        DDD       ", "    B DDDDDDD B   ", "     DDDDDDDDD    ", "    DDDD   DDDD   ", "    DDD  C  DDD   ", "   DDD  CCC  DDD  ", " B DDD CC CC DDD B", "   DDD  CCC  DDD  ", "    DDD  C  DDD   ", "    DDDD   DDDD   ", "     DDDDDDDDD    ", "    B DDDDDDD B   ", "        DDD       ", "                  ", "         B        "},
            new String[] {"         C        ", "         C        ", "         C        ", "    C    C    C   ", "     C   C   C    ", "      C  C  C     ", "       C C C      ", "        C C       ", " CCCCCCC   CCCCCCC", "        C C       ", "       C C C      ", "      C  C  C     ", "     C   C   C    ", "    C    C    C   ", "         C        ", "         C        ", "         C        "},
        },
                LayerLayout.part('A', "vacuum_plasma_pump", StructureRole.ENERGY_INPUT),
                LayerLayout.part('B', "tokamak_magnetic_coil_exp", StructureRole.CASING),
                LayerLayout.part('C', "tokamak_magnetic_conductor_exp", StructureRole.ITEM_FLUID_INPUT),
                LayerLayout.part('D', "tokamak_magnetic_wall_exp", StructureRole.CASING),
                LayerLayout.part('F', "tokamak_plasma_pipe", StructureRole.ITEM_FLUID_INPUT),
                LayerLayout.part('G', "tokamak_coolant_pump", StructureRole.CASING),
                LayerLayout.oneOf('H', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("tank_wall")),
                LayerLayout.part('W', "tank_wall", StructureRole.ENERGY_INPUT)
        );
    }

    /** tile/multiblock/machine/FusionReactorTokamakT1.java offset -12,-1,0. */
    public static StructureLayout fusion_tokamak_t1() {
        return LayerLayout.build("fusion_tokamak_t1", -12, -1, 0, new String[][] {
            new String[] {"                           ", "             BBB           ", "             BBB           ", "             BBB           ", "       B     BBB     B     ", "      BBB    BBB    BBB    ", "       BBB   BBB   BBB     ", "        BBB  BBB  BBB      ", " AAA     BBB BBB BBB       ", " AAA      BBBBBBBBB        ", " AAA       BB   BB         ", "WWABBBBBBBBB     BBBBBBBBB ", "HWABBBBBBBBB     BBBBBBBBB ", "WWABBBBBBBBB     BBBBBBBBB ", " AAA       BB   BB         ", " AAA      BBBBBBBBB        ", " AAA     BBB BBB BBB       ", "        BBB  BBB  BBB      ", "       BBB   BBB   BBB     ", "      BBB    BBB    BBB    ", "       B     BBB     B     ", "             BBB           ", "             BBB           ", "             BBB           ", "                           ", "                           ", "                           "},
            new String[] {"             BBB           ", "             BBB           ", "             BBB           ", "             BBB           ", "       B     BBB     B     ", "      BBB    BBB    BBB    ", "       BBB   BBB   BBB     ", "        BBB  BBB  BBB      ", " AAA     BBB BBB BBB       ", " CCCCCCCCCBBBBBBBBB        ", " CCCCCCCCCCBB   BB         ", "HWBBBBBBBBBB     BBBBBBBBBB", " HBBBBBBBBBB     BBBBBBBBBB", "HWBBBBBBBBBB     BBBBBBBBBB", " CCCCCCCCCCBB   BB         ", " CCCCCCCCCBBBBBBBBB        ", " AAA     BBB BBB BBB       ", "        BBB  BBB  BBB      ", "       BBB   BBB   BBB     ", "      BBB    BBB    BBB    ", "       B     BBB     B     ", "             BBB           ", "             BBB           ", "             BBB           ", "             BBB           ", "                           ", "                           "},
            new String[] {"             DDD           ", "             DDD           ", "                           ", "                           ", "       D             D     ", "      D               D    ", "           EEEEEEE         ", "          EEEEEEEEE        ", " AAA     EEEEEEEEEEE       ", " CCCCCCCEEEEEBBBEEEEE      ", " CCCCCCCEEEEBBBBBEEEE      ", "WWDD    EEEBB   BBEEE    DD", "HWDD    EEEBB   BBEEE    DD", "WWDD    EEEBB   BBEEE    DD", " CCCCCCCEEEEBBBBBEEEE      ", " CCCCCCCEEEEEBBBEEEEE      ", " AAA     EEEEEEEEEEE       ", "          EEEEEEEEE        ", "          FEEEEEEEF        ", "      D   FFFFFFFFF   D    ", "       D  FFFFFFFFF  D     ", "          FFFFFFFFF        ", "          FFFFFFFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "                           ", "                           ", "       D    EEEEE    D     ", "      D   EEEEEEEEE   D    ", "        EEE       EEE      ", "        EE         EE      ", " AAA   EE    EEE    EE     ", " AAA   E    EBBBE    E     ", " AAA  EE   EBBBBBE   EE    ", " GDD  EE  EBB   BBE  EE  DD", " CDD  EE  EBB   BBE  EE  DD", " GDD  EE  EBB   BBE  EE  DD", " AAA  EE   EBBBBBE   EE    ", " AAA   E    EBBBE    E     ", " AAA   EE    EEE    EE     ", "        EE         EE      ", "        EEE       EEE      ", "      D   EEEEEEEEE   D    ", "       D  FFEEEEEFF  D     ", "          FFFFFFFFF        ", "          FFFFFFFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "                           ", "           EEEEEEE         ", "       D EEE     EEE D     ", "      D EE         EE D    ", "       E             E     ", "      EE             EE    ", "      E      EEE      E    ", "     EE     EBBBE     EE   ", "     E     EBBBBBE     E   ", "  DD E    EBB   BBE    E DD", "  DD E    EBB   BBE    E DD", "  DD E    EBB   BBE    E DD", "     E     EBBBBBE     E   ", "     EE     EBBBE     EE   ", "      E      EEE      E    ", "      EE             EE    ", "       E             E     ", "      D EE         EE D    ", "       D EEE     EEE D     ", "          FEEEEEEEF        ", "          FFFFFFFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "             EEE           ", "          EEE   EEE        ", "       DEE         EED     ", "      DE             ED    ", "      E               E    ", "      E               E    ", "     E       EEE       E   ", "     E      EBBBE      E   ", "     E     EBBBBBE     E   ", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "     E     EBBBBBE     E   ", "     E      EBBBE      E   ", "     E       EEE       E   ", "      E               E    ", "      E               E    ", "      DE             ED    ", "       DEE         EED     ", "          EEE   EEE        ", "          FFFEEEFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "           EEEEEEE         ", "         EE       EE       ", "       DE           ED     ", "      DE             ED    ", "      E               E    ", "     E                 E   ", "     E       EEE       E   ", "    E       EBBBE       E  ", "    E      EBBBBBE      E  ", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "    E      EBBBBBE      E  ", "    E       EBBBE       E  ", "     E       EEE       E   ", "     E                 E   ", "      E               E    ", "      DE             ED    ", "       DE           ED     ", "         EE       EE       ", "          FEEEEEEEF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "           EEEEEEE         ", "         EE       EE       ", "       DE           ED     ", "      DE             ED    ", "      E               E    ", "     E                 E   ", "     E       EEE       E   ", "    E       EBBBE       E  ", "    E      EBBBBBE      E  ", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "    E      EBBBBBE      E  ", "    E       EBBBE       E  ", "     E       EEE       E   ", "     E                 E   ", "      E               E    ", "      DE             ED    ", "       DE           ED     ", "         EE       EE       ", "          FEEEEEEEF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "             EEE           ", "          EEE   EEE        ", "       DEE         EED     ", "      DE             ED    ", "      E               E    ", "      E               E    ", "     E       EEE       E   ", "     E      EBBBE      E   ", "     E     EBBBBBE     E   ", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "  DDE     EBB   BBE     EDD", "     E     EBBBBBE     E   ", "     E      EBBBE      E   ", "     E       EEE       E   ", "      E               E    ", "      E               E    ", "      DE             ED    ", "       DEE         EED     ", "          EEE   EEE        ", "          FFFEEEFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "                           ", "           EEEEEEE         ", "       D EEE     EEE D     ", "      D EE         EE D    ", "       E             E     ", "      EE             EE    ", "      E      EEE      E    ", "     EE     EBBBE     EE   ", "     E     EBBBBBE     E   ", "  DD E    EBB   BBE    E DD", "  DD E    EBB   BBE    E DD", "  DD E    EBB   BBE    E DD", "     E     EBBBBBE     E   ", "     EE     EBBBE     EE   ", "      E      EEE      E    ", "      EE             EE    ", "       E             E     ", "      D EE         EE D    ", "       D EEE     EEE D     ", "          FEEEEEEEF        ", "          FFFFFFFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "                           ", "                           ", "       D    EEEEE    D     ", "      D   EEEEEEEEE   D    ", "        EEE       EEE      ", "        EE         EE      ", "       EE    EEE    EE     ", "       E    EBBBE    E     ", "      EE   EBBBBBE   EE    ", "  DD  EE  EBB   BBE  EE  DD", "  DD  EE  EBB   BBE  EE  DD", "  DD  EE  EBB   BBE  EE  DD", "      EE   EBBBBBE   EE    ", "       E    EBBBE    E     ", "       EE    EEE    EE     ", "        EE         EE      ", "        EEE       EEE      ", "      D   EEEEEEEEE   D    ", "       D  FFEEEEEFF  D     ", "          FFFFFFFFF        ", "          FFFFFFFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             DDD           ", "             DDD           ", "                           ", "                           ", "       D             D     ", "      D               D    ", "           EEEEEEE         ", "          EEEEEEEEE        ", "         EEEEEEEEEEE       ", "        EEEEEBBBEEEEE      ", "        EEEEBBBBBEEEE      ", "  DD    EEEBB   BBEEE    DD", "  DD    EEEBB   BBEEE    DD", "  DD    EEEBB   BBEEE    DD", "        EEEEBBBBBEEEE      ", "        EEEEEBBBEEEEE      ", "         EEEEEEEEEEE       ", "          EEEEEEEEE        ", "          FEEEEEEEF        ", "      D   FFFFFFFFF   D    ", "       D  FFFFFFFFF  D     ", "          FFFFFFFFF        ", "          FFFFFFFFF        ", "          FFFDDDFFF        ", "          FFFDDDFFF        ", "          FFFFFFFFF        ", "          FFFFFFFFF        "},
            new String[] {"             BBB           ", "             BBB           ", "             BBB           ", "             BBB           ", "       B     BBB     B     ", "      BBB    BBB    BBB    ", "       BBB   BBB   BBB     ", "        BBB  BBB  BBB      ", "         BBB BBB BBB       ", "          BBBBBBBBB        ", "           BB   BB         ", "  BBBBBBBBBB     BBBBBBBBBB", "  BBBBBBBBBB     BBBBBBBBBB", "  BBBBBBBBBB     BBBBBBBBBB", "           BB   BB         ", "          BBBBBBBBB        ", "         BBB BBB BBB       ", "        BBB  BBB  BBB      ", "       BBB   BBB   BBB     ", "      BBB    BBB    BBB    ", "       B     BBB     B     ", "             BBB           ", "             BBB           ", "             BBB           ", "             BBB           ", "                           ", "                           "},
            new String[] {"             BBB           ", "             BBB           ", "             BBB           ", "             BBB           ", "       B     BBB     B     ", "      BBB    BBB    BBB    ", "       BBB   BBB   BBB     ", "        BBB  BBB  BBB      ", "         BBB BBB BBB       ", "          BBBBBBBBB        ", "           BB   BB         ", "  BBBBBBBBBB     BBBBBBBBBB", "  BBBBBBBBBB     BBBBBBBBBB", "  BBBBBBBBBB     BBBBBBBBBB", "           BB   BB         ", "          BBBBBBBBB        ", "         BBB BBB BBB       ", "        BBB  BBB  BBB      ", "       BBB   BBB   BBB     ", "      BBB    BBB    BBB    ", "       B     BBB     B     ", "             BBB           ", "             BBB           ", "             BBB           ", "             BBB           ", "                           ", "                           "},
        },
                LayerLayout.part('A', "vacuum_plasma_pump", StructureRole.ENERGY_INPUT),
                LayerLayout.part('B', "tokamak_magnetic_conductor_t1", StructureRole.CASING),
                LayerLayout.part('C', "tokamak_plasma_pipe", StructureRole.ITEM_FLUID_INPUT),
                LayerLayout.part('D', "tokamak_magnetic_coil_t1", StructureRole.CASING),
                LayerLayout.part('E', "tokamak_magnetic_wall_t1", StructureRole.CASING),
                LayerLayout.part('F', "tokamak_neutron_heator", StructureRole.CASING),
                LayerLayout.part('G', "tokamak_coolant_pump", StructureRole.CASING),
                LayerLayout.oneOf('H', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("tank_wall")),
                LayerLayout.part('W', "tank_wall", StructureRole.ENERGY_INPUT)
        );
    }

    /** tile/multiblock/machine/laser/LaserFusionExperimental.java offset -3,0,-3. */
    public static StructureLayout laser_fusion_experimental() {
        return LayerLayout.build("laser_fusion_experimental", -3, 0, -3, new String[][] {
            new String[] {"   S   ", "  PPP  ", " PPPPP ", "PPP PPP", " PPPPP ", "  PPP  ", "   P   "},
            new String[] {"  PPP  ", " P   P ", "P  L  P", "P I I P", "P  L  P", " P   P ", "  PPP  "},
            new String[] {" PPPPP ", "P     P", "P  L  P", "P  A  P", "P  L  P", "P     P", " PPPPP "},
            new String[] {"PPP PPP", "P  L  P", "  LAL  ", "P A A P", "  LAL  ", "P  L  P", "PPP PPP"},
            new String[] {" PPPPP ", "P     P", "P  L  P", "P  C  P", "P  L  P", "P     P", " PPPPP "},
            new String[] {"  PPP  ", " P   P ", "P  L  P", "P C C P", "P  L  P", " P   P ", "  PPP  "},
            new String[] {"   S   ", "  PPP  ", " PPPPP ", "PPP PPP", " PPPPP ", "  PPP  ", "   P   "},
        },
                LayerLayout.part('P', "tank_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('S', "laser_fusion_pulse_storage_module", StructureRole.CASING),
                LayerLayout.part('L', "laser_fusion_focusing_array", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "laser_fusion_target_injector", StructureRole.ITEM_IO),
                LayerLayout.air('A'),
                LayerLayout.part('C', "laser_fusion_neutron_product_collector", StructureRole.ITEM_FLUID_OUTPUT)
        );
    }

    /** tile/multiblock/machine/laser/LaserFusionIndustrial.java offset -5,0,-5. */
    public static StructureLayout laser_fusion_industrial() {
        return LayerLayout.build("laser_fusion_industrial", -5, 0, -5, new String[][] {
            new String[] {"     S     ", "   PPPPP   ", "  PPPPPPP  ", " PPPPPPPPP ", " PPPPPPPPP ", "PPPPP PPPPP", " PPPPPPPPP ", " PPPPPPPPP ", "  PPPPPPP  ", "   PPPPP   ", "     P     "},
            new String[] {"   PPSPP   ", " PP     PP ", " P       P ", "P   L L   P", "P   L L   P", "P  I   I  P", "P   L L   P", "P   L L   P", " P       P ", " PP     PP ", "   PPSPP   "},
            new String[] {"  PPPSPPP  ", " P       P ", "P   L L   P", "P  L   L  P", "P         P", "P L   A L P", "P         P", "P  L   L  P", "P   L L   P", " P       P ", "  PPPSPPP  "},
            new String[] {" PPPPPPPPP ", "P   L L   P", "P L     L P", "P    A    P", "P L  A  L P", "P    A    P", "P L  A  L P", "P    A    P", "P L     L P", "P   L L   P", " PPPPPPPPP "},
            new String[] {" PPPPPPPPP ", "P  L   L  P", "P         P", "P   A A   P", "P   A A   P", "P A A A A P", "P   A A   P", "P   A A   P", "P         P", "P  L   L  P", " PPPPPPPPP "},
            new String[] {"PPPPP PPPPP", "P         P", "P L  A  L P", "P   A A   P", "P  A   A  P", "  A  C  A  ", "P  A   A  P", "P   A A   P", "P L  A  L P", "P         P", "PPPPP PPPPP"},
            new String[] {" PPPPPPPPP ", "P  L   L  P", "P         P", "P   A A   P", "P   A A   P", "P A A A A P", "P   A A   P", "P   A A   P", "P         P", "P  L   L  P", " PPPPPPPPP "},
            new String[] {" PPPPPPPPP ", "P   L L   P", "P L     L P", "P    A    P", "P L  A  L P", "P    A    P", "P L  A  L P", "P    A    P", "P L     L P", "P   L L   P", " PPPPPPPPP "},
            new String[] {"  PPPPPPP  ", " P       P ", "P   L L   P", "P  L   L  P", "P         P", "P L   C L P", "P         P", "P  L   L  P", "P   L L   P", " P       P ", "  PPPPPPP  "},
            new String[] {"   PPSPP   ", " PP     PP ", " P       P ", "P   L L   P", "P   L L   P", "P  C   C  P", "P   L L   P", "P   L L   P", " P       P ", " PP     PP ", "   PPSPP   "},
            new String[] {"     S     ", "   PPPPP   ", "  PPPPPPP  ", " PPPPPPPPP ", " PPPPPPPPP ", "PPPPP PPPPP", " PPPPPPPPP ", " PPPPPPPPP ", "  PPPPPPP  ", "   PPPPP   ", "     P     "},
        },
                LayerLayout.part('P', "tank_wall", StructureRole.CASING),
                LayerLayout.part('S', "laser_fusion_pulse_storage_module", StructureRole.CASING),
                LayerLayout.part('L', "laser_fusion_focusing_array", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "laser_fusion_target_injector", StructureRole.ITEM_IO),
                LayerLayout.air('A'),
                LayerLayout.part('C', "laser_fusion_neutron_product_collector", StructureRole.ITEM_FLUID_OUTPUT)
        );
    }

    /** tile/multiblock/machine/CatalyticReactor.java offset -2,-1,0. */
    public static StructureLayout catalytic_reactor_ev() {
        return LayerLayout.build("catalytic_reactor_ev", -2, -1, 0, new String[][] {
            new String[] {"CCCCC", "CCECC", "CCCCC", "CCCCC", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C B C", "C   C", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C B C", "C   C", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C B C", "C   C", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C I C", "C   C", "CCCCC"},
        },
                LayerLayout.part('C', "catalytic_reactor_casing", StructureRole.CASING),
                LayerLayout.part('B', "catalytic_reactor_catalyst_bed", StructureRole.CASING),
                LayerLayout.part('E', "catalytic_reactor_energy_port", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "catalytic_reactor_io_port", StructureRole.ITEM_FLUID_IO)
        );
    }

    /** tile/multiblock/machine/CatalyticReactor.java offset -2,-1,0. */
    public static StructureLayout catalytic_reactor_iv() {
        return LayerLayout.build("catalytic_reactor_iv", -2, -1, 0, new String[][] {
            new String[] {"CCCCC", "CCECC", "CCCCC", "CCCCC", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C B C", "C   C", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C B C", "C   C", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C B C", "C   C", "CCCCC"},
            new String[] {"CCCCC", "C   C", "C I C", "C   C", "CCCCC"},
        },
                LayerLayout.part('C', "catalytic_reactor_casing", StructureRole.CASING),
                LayerLayout.part('B', "catalytic_reactor_catalyst_bed", StructureRole.CASING),
                LayerLayout.part('E', "catalytic_reactor_energy_port", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "catalytic_reactor_io_port", StructureRole.ITEM_FLUID_IO)
        );
    }

    /** tile/multiblock/machine/QuantumSilverSynthesisChamber.java offset -1,0,-1. */
    public static StructureLayout quantum_gold_chamber() {
        return LayerLayout.build("quantum_gold_chamber", -1, 0, -1, new String[][] {
            new String[] {"QEQ", "Q D", "QQQ"},
            new String[] {"QGQ", "GLG", "QGQ"},
            new String[] {"SSS", "SRS", "SSS"},
        },
                LayerLayout.part('Q', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('D', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.part('E', "aluminium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('G', "quantum_gold_drive_module", StructureRole.CASING),
                LayerLayout.part('L', "quantum_gold_lattice_stabilizer", StructureRole.CASING),
                LayerLayout.part('S', "quantum_stabilization_substrate", StructureRole.CASING),
                LayerLayout.part('R', "entanglement_channel_module", StructureRole.CASING)
        );
    }

    /** tile/multiblock/machine/QuantumObservationTower.java offset -1,-2,-1. */
    public static StructureLayout quantum_observation_tower() {
        return LayerLayout.build("quantum_observation_tower", -1, -2, -1, new String[][] {
            new String[] {"WWW", "WXW", "WEW"},
            new String[] {"WIW", "BSB", "WIW"},
            new String[] {"RCR", "DKS", "RCR"},
            new String[] {"WIW", "BSB", "WIW"},
            new String[] {"WWW", "WEW", "WWW"},
        },
                LayerLayout.part('W', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('B', "quantum_stabilization_substrate", StructureRole.CASING),
                LayerLayout.part('C', "entanglement_channel_module", StructureRole.CASING),
                LayerLayout.part('R', "quantum_readout_coil", StructureRole.CASING),
                LayerLayout.part('D', "quantum_gold_drive_module", StructureRole.CASING),
                LayerLayout.part('S', "quantum_gold_lattice_stabilizer", StructureRole.CASING),
                LayerLayout.part('E', "aluminium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.oneOf('X', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("quantum_coherence_chamber_wall_31111")),
                LayerLayout.controller('K')
        );
    }

    /** tile/multiblock/machine/MicrogravityCrystalGrowthMachine.java offset 0,0,-1. */
    public static StructureLayout microgravity_crystal_growth() {
        return LayerLayout.build("microgravity_crystal_growth", 0, 0, -1, new String[][] {
            new String[] {"WCW", "WWW", "WWW"},
            new String[] {"WIW", "W W", "WOW"},
            new String[] {"WWW", "WEW", "WWW"},
        },
                LayerLayout.part('W', "high_shield_laminated_wall", StructureRole.CASING),
                LayerLayout.controller('C'),
                LayerLayout.part('I', "sealed_access_hatch", StructureRole.ITEM_FLUID_INPUT),
                LayerLayout.part('O', "sealed_access_hatch", StructureRole.ITEM_FLUID_OUTPUT),
                LayerLayout.part('E', "room_energy_and_status_port", StructureRole.ENERGY_INPUT)
        );
    }

    /** tile/multiblock/machine/CentrifugalMicrogravityController.java offset -4,0,-4. */
    public static StructureLayout centrifugal_microgravity() {
        return LayerLayout.build("centrifugal_microgravity", -4, 0, -4, new String[][] {
            new String[] {"AWRWPWRWA", "WWWWWWWWW", "WWWWWWWWW", "WWWWWWWWW", "WWWWCWWWW", "WWWWWWWWW", "WWWWWWWWW", "WWWWWWWWW", "AWRWHWRWA"},
            new String[] {"WWWWWWWWW", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"WWWWWWWWW", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"WWWWWWWWW", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"WWWWWWWWW", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"WWWWWWWWW", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"WWWWWWWWW", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"WWWWWWWWW", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "W       W", "WWWWWWWWW"},
            new String[] {"AWRWWWRWA", "WWWWWWWWW", "WWWWWWWWW", "WWWWWWWWW", "WWWWWWWWW", "WWWWWWWWW", "WWWWWWWWW", "WWWWWWWWW", "AWRWWWRWA"},
        },
                LayerLayout.part('W', "high_shield_laminated_wall", StructureRole.CASING),
                LayerLayout.part('R', "counter_rotating_mass_ring", StructureRole.CASING),
                LayerLayout.part('A', "gyro_stabilization_anchor", StructureRole.CASING),
                LayerLayout.part('H', "sealed_access_hatch", StructureRole.CASING),
                LayerLayout.part('P', "room_energy_and_status_port", StructureRole.ENERGY_INPUT),
                LayerLayout.controller('C')
        );
    }

    /** tile/multiblock/research/ai/AiFlowControlCenter.java offset -2,0,0. */
    public static StructureLayout ai_flow_control() {
        return LayerLayout.build("ai_flow_control", -2, 0, 0, new String[][] {
            new String[] {"WWWWW", "WWWWW", " WWWW", "WWWWW", "WWWWW"},
            new String[] {"WWWWW", "W   W", "W R W", "W M W", "WWWWW"},
            new String[] {"WWWWW", "W M W", "W R W", "W M W", "WWWWW"},
            new String[] {"WWWWW", "W   W", "W M W", "W R W", "WWWWW"},
            new String[] {"WWWWW", "WWWWW", "WWWWW", "WWWWW", "WWWWW"},
        },
                LayerLayout.part('W', "ai_compute_frame", StructureRole.CASING),
                LayerLayout.part('M', "ai_high_bandwidth_memory_bank", StructureRole.CASING),
                LayerLayout.part('R', "ai_routing_matrix", StructureRole.CASING)
        );
    }

    /** tile/multiblock/research/ai/AiFillPlanningCenter.java offset -2,0,0. */
    public static StructureLayout ai_fill_planning() {
        return LayerLayout.build("ai_fill_planning", -2, 0, 0, new String[][] {
            new String[] {"WWWWW", "WWWWW", " WWWW", "WWWWW", "WWWWW"},
            new String[] {"WWWWW", "W R W", "W M W", "W R W", "WWWWW"},
            new String[] {"WWWWW", "W M W", "W R W", "W M W", "WWWWW"},
            new String[] {"WWWWW", "W R W", "W M W", "W R W", "WWWWW"},
            new String[] {"WWWWW", "WWWWW", "WWWWW", "WWWWW", "WWWWW"},
        },
                LayerLayout.part('W', "ai_compute_frame", StructureRole.CASING),
                LayerLayout.part('M', "ai_high_bandwidth_memory_bank", StructureRole.CASING),
                LayerLayout.part('R', "ai_packing_planner", StructureRole.CASING)
        );
    }

    /** tile/multiblock/research/ai/AiPatternRecognitionCenter.java offset -2,0,0. */
    public static StructureLayout ai_pattern_recognition() {
        return LayerLayout.build("ai_pattern_recognition", -2, 0, 0, new String[][] {
            new String[] {"WWWWW", "WWWWW", " WWWW", "WWWWW", "WWWWW"},
            new String[] {"WWWWW", "W M W", "W   W", "W M W", "WWWWW"},
            new String[] {"WWWWW", "W R W", "W M W", "W R W", "WWWWW"},
            new String[] {"WWWWW", "W M W", "W R W", "W M W", "WWWWW"},
            new String[] {"WWWWW", "WWWWW", "WWWWW", "WWWWW", "WWWWW"},
        },
                LayerLayout.part('W', "ai_compute_frame", StructureRole.CASING),
                LayerLayout.part('M', "ai_high_bandwidth_memory_bank", StructureRole.CASING),
                LayerLayout.part('R', "ai_recognition_matrix", StructureRole.CASING)
        );
    }

    /** tile/multiblock/research/QuantumStateAnalysisStation.java offset -1,0,-1. */
    public static StructureLayout quantum_state_analysis_station() {
        return LayerLayout.build("quantum_state_analysis_station", -1, 0, -1, new String[][] {
            new String[] {"QIQ", "QKQ", "QCQ"},
            new String[] {"QRQ", "QGQ", "QRQ"},
            new String[] {"QQQ", "QQQ", "QQQ"},
        },
                LayerLayout.part('Q', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('R', "quantum_readout_coil", StructureRole.CASING),
                LayerLayout.part('G', "quantum_stabilization_substrate", StructureRole.CASING),
                LayerLayout.part('I', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.oneOf('C', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("quantum_coherence_chamber_wall_31111")),
                LayerLayout.controller('K')
        );
    }

    /** tile/multiblock/research/EarlyResearchAssembler.java offset 0,0,0. */
    public static StructureLayout early_research_assembler() {
        return LayerLayout.build("early_research_assembler", 0, 0, 0, new String[][] {
            new String[] {" W", "TW", "WW"},
            new String[] {" W", " W", " W"},
        },
                LayerLayout.block('T', "minecraft:crafting_table", StructureRole.CASING),
                LayerLayout.part('W', "bronze_wall", StructureRole.CASING)
        );
    }

    /** tile/multiblock/research/SubquantumStructureAnalysisStation.java offset -1,0,-1. */
    public static StructureLayout subquantum_structure_analysis_station() {
        return LayerLayout.build("subquantum_structure_analysis_station", -1, 0, -1, new String[][] {
            new String[] {"QIQ", "QKQ", "QCQ"},
            new String[] {"QRQ", "QGQ", "QRQ"},
            new String[] {"QQQ", "QLQ", "QQQ"},
            new String[] {"QQQ", "QQQ", "QQQ"},
        },
                LayerLayout.part('Q', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('R', "quantum_readout_coil", StructureRole.CASING),
                LayerLayout.part('G', "quantum_stabilization_substrate", StructureRole.CASING),
                LayerLayout.part('L', "entanglement_channel_module", StructureRole.CASING),
                LayerLayout.part('I', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.oneOf('C', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("quantum_coherence_chamber_wall_31111")),
                LayerLayout.controller('K')
        );
    }

    /** tile/multiblock/machine/SubquantumInterferometer.java offset -2,0,-2. */
    public static StructureLayout subquantum_interferometer() {
        return LayerLayout.build("subquantum_interferometer", -2, 0, -2, new String[][] {
            new String[] {"WWWWW", "WEWIW", "WIKIW", "WWCWW", "WWWWW"},
            new String[] {"WWWWW", "WRSRW", "WHDHW", "WRSRW", "WWWWW"},
            new String[] {"WWWWW", "WDHDW", "WSSSW", "WDHDW", "WWWWW"},
            new String[] {"WWWWW", "WRLRW", "WDHDW", "WRLRW", "WWWWW"},
            new String[] {"WWWWW", "WSSSW", "WSLSW", "WSSSW", "WWWWW"},
        },
                LayerLayout.part('W', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('S', "quantum_stabilization_substrate", StructureRole.CASING),
                LayerLayout.part('H', "entanglement_channel_module", StructureRole.CASING),
                LayerLayout.part('R', "quantum_readout_coil", StructureRole.CASING),
                LayerLayout.part('D', "quantum_gold_drive_module", StructureRole.CASING),
                LayerLayout.part('L', "quantum_gold_lattice_stabilizer", StructureRole.CASING),
                LayerLayout.part('E', "aluminium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.oneOf('C', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("quantum_coherence_chamber_wall_31111")),
                LayerLayout.controller('K')
        );
    }

    /** tile/multiblock/machine/QuarkCoupler.java offset -2,0,-2. */
    public static StructureLayout quark_coupler() {
        return LayerLayout.build("quark_coupler", -2, 0, -2, new String[][] {
            new String[] {"QQQQQ", "QEQIQ", "Q K Q", "QSCSQ", "QQQQQ"},
            new String[] {"QQQQQ", "QDMDQ", "QMQMQ", "QDMDQ", "QQQQQ"},
            new String[] {"QQQQQ", "QMDMQ", "DQSQD", "QMDMQ", "QQQQQ"},
            new String[] {"QQQQQ", "QQQQQ", "QQQQQ", "QQQQQ", "QQQQQ"},
        },
                LayerLayout.part('Q', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('D', "quark_phase_coil", StructureRole.CASING),
                LayerLayout.part('M', "subquantum_anchor_layer", StructureRole.CASING),
                LayerLayout.part('S', "quantum_stabilization_substrate", StructureRole.CASING),
                LayerLayout.part('E', "aluminium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.oneOf('C', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("quantum_coherence_chamber_wall_31111")),
                LayerLayout.controller('K')
        );
    }

    /** tile/multiblock/machine/QuantumOrganicProductionUnit.java offset -1,0,-1. */
    public static StructureLayout quantum_organic_production_unit() {
        return LayerLayout.build("quantum_organic_production_unit", -1, 0, -1, new String[][] {
            new String[] {"QEQ", "Q D", "QQQ"},
            new String[] {"QGQ", "GLG", "QGQ"},
            new String[] {"QSQ", "SRS", "QSQ"},
            new String[] {"QCQ", "QQQ", "QQQ"},
        },
                LayerLayout.part('Q', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('G', "quantum_gold_drive_module", StructureRole.CASING),
                LayerLayout.part('L', "quantum_gold_lattice_stabilizer", StructureRole.CASING),
                LayerLayout.part('S', "quantum_stabilization_substrate", StructureRole.CASING),
                LayerLayout.part('R', "entanglement_channel_module", StructureRole.CASING),
                LayerLayout.part('E', "aluminium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('D', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.oneOf('C', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("quantum_coherence_chamber_wall_31111"))
        );
    }

    /** tile/machine/QuantumCommunicationRelay.java offset -1,0,-1. */
    public static StructureLayout quantum_communication_relay() {
        return LayerLayout.build("quantum_communication_relay", -1, 0, -1, new String[][] {
            new String[] {"QEQ", "QKQ", "QCQ"},
            new String[] {"QHQ", "QIQ", "QHQ"},
            new String[] {"QQQ", "QQQ", "QQQ"},
        },
                LayerLayout.part('Q', "quantum_coherence_chamber_wall_31111", StructureRole.CASING),
                LayerLayout.part('H', "entanglement_channel_module", StructureRole.CASING),
                LayerLayout.part('E', "aluminium_wall", StructureRole.ENERGY_INPUT),
                LayerLayout.part('I', "aluminium_wall", StructureRole.ITEM_FLUID_IO),
                LayerLayout.oneOf('C', StructureRole.CASING, CellMatch.block("gt6ktfruaddon:wireless_compute_node_aluminium"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster"),
                        CellMatch.block("gt6ktfruaddon:compute_cluster_simple"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_stainless"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_chromium"),
                        CellMatch.block("gt6ktfruaddon:wireless_compute_node_titanium"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadah"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_naquadria"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_enriched"),
                        CellMatch.block("gt6ktfruaddon:quantum_compute_node_trinaquadalloy"),
                        CellMatch.part("quantum_coherence_chamber_wall_31111")),
                LayerLayout.controller('K')
        );
    }

}
