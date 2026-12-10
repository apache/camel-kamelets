/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import java.util.stream.Stream;

import org.citrusframework.api.common.TestLoader;
import org.citrusframework.container.SequenceBeforeTest;
import org.citrusframework.http.server.HttpServer;
import org.citrusframework.junit.jupiter.CitrusSupport;
import org.citrusframework.junit.jupiter.CitrusTestFactory;
import org.citrusframework.junit.jupiter.CitrusTestFactorySupport;
import org.citrusframework.spi.BindToRegistry;
import org.junit.jupiter.api.DynamicTest;

import static org.citrusframework.actions.CreateVariablesAction.Builder.createVariables;
import static org.citrusframework.http.endpoint.builder.HttpEndpoints.http;

/**
 * Tests the ai-guardrail-source Kamelet: a langchain4j-agent with the guardrail tag "support" asks a Citrus HTTP server
 * that stands in for the OpenAI chat completions API. A text without a social security number reaches the model, a
 * text with one is rejected by the guardrail before the model is called.
 */
@CitrusSupport
public class AiGuardrailIT {

    private final int guardrailServerPort = ServerPorts.next();

    @BindToRegistry
    HttpServer aiGuardrailServer = http()
                .server()
                .port(guardrailServerPort)
                .timeout(120000L)
                .autoStart(true)
                .build();

    @BindToRegistry
    public SequenceBeforeTest beforeAiGuardrail() {
        return new SequenceBeforeTest.Builder().onTests("ai-guardrail-*").actions(
                createVariables().variable("ai.guardrail.server.port", String.valueOf(guardrailServerPort))
        ).build();
    }

    @CitrusTestFactory
    public Stream<DynamicTest> aiGuardrail() {
        return CitrusTestFactorySupport.factory(TestLoader.YAML).packageScan("aiguardrail");
    }
}
