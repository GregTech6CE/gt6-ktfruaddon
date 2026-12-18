package com.lombinaxmasson.gt6ktfruaddon.research;

import gregtech.api.addon.platform.BehaviorState;

/** Analysis tasks must belong to the selected project. Old aggregate counters grant no new rights. */
final class QuantumResearch {
    private QuantumResearch() {}

    static ResearchProjects.Work task(BehaviorState state, boolean subquantum) {
        return ResearchProjects.find(state, subquantum ? "SubquantumStructureAnalysisTask" : "DataAnalysisTask", t -> true);
    }
}
