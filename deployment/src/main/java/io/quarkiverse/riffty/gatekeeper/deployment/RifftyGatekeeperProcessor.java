package io.quarkiverse.riffty.gatekeeper.deployment;

import io.quarkiverse.riffty.gatekeeper.runtime.RifftyGatekeeperProducer;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.FeatureBuildItem;

public class RifftyGatekeeperProcessor {

    private static final String FEATURE = "riffty-gatekeeper";

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    AdditionalBeanBuildItem registerProducer() {
        return AdditionalBeanBuildItem.unremovableOf(RifftyGatekeeperProducer.class);
    }
}
