package com.ravcube.jcube.test.common.container;

import org.testcontainers.containers.Network;

public final class TestContainerNetwork {

    private static final Network NETWORK = Network.newNetwork();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(NETWORK::close, "ravcube-test-network-stop"));
    }

    private TestContainerNetwork() {
    }

    public static Network get() {
        return NETWORK;
    }
}
