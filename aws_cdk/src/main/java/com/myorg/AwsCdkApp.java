package com.myorg;

import software.amazon.awscdk.App;
import software.amazon.awscdk.Environment;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.services.ec2.Vpc;

import java.util.Arrays;

public class AwsCdkApp {

    public static void main(final String[] args) {

        App app = new App();

        VpcStack vpc = new VpcStack(app, "Vpc");

        ClusterStack clusterStack = new ClusterStack(app, "Cluster", vpc.getVpc());
        clusterStack.addDependency(vpc);

        SnSStack snSStack = new SnSStack(app, "Sns");
        RdsStack rdsStack = new RdsStack(app, "Rds", vpc.getVpc());
        rdsStack.addDependency(vpc);

        Service01Stack service01Stack = new Service01Stack(app, "Service01", clusterStack.getCluster(), snSStack.getProductEventsTopic());
        service01Stack.addDependency(clusterStack);
        service01Stack.addDependency(rdsStack);
        service01Stack.addDependency(snSStack);

        Service02Stack service02Stack = new Service02Stack(app, "Service02",
                clusterStack.getCluster());

        app.synth();
    }
}

