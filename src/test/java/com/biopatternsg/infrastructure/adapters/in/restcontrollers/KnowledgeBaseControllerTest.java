/*
 * Copyright © 2026 biopatternsg (biopatternsg@gmail.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.biopatternsg.infrastructure.adapters.in.restcontrollers;

import jakarta.ws.rs.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("KnowledgeBaseController - REST path contract verification")
class KnowledgeBaseControllerTest {

    @Test
    @DisplayName("Controller class must expose base path /knowledge-base")
    void controllerClassShouldExposeKnowledgeBasePath() {
        Path pathAnnotation = KnowledgeBaseController.class.getAnnotation(Path.class);

        assertThat(pathAnnotation).isNotNull();
        assertThat(pathAnnotation.value()).isEqualTo("/knowledge-base");
    }

    @Test
    @DisplayName("Controller must preserve all expected sub-paths under /knowledge-base")
    void controllerShouldPreserveAllExpectedSubPaths() {
        Set<String> methodPaths = Arrays.stream(KnowledgeBaseController.class.getDeclaredMethods())
                .map(method -> method.getAnnotation(Path.class))
                .filter(annotation -> annotation != null)
                .map(Path::value)
                .collect(Collectors.toSet());

        assertThat(methodPaths).contains(
                "/build-pairs",
                "/search-pubmed-ids-by-pairs",
                "/search-pubtator-by-pmids",
                "/generate-kb",
                "/generate-aligned-objects",
                "/kb-objects/{pipelineId}",
                "/kb-objects/{pipelineId}/by-name/{name}",
                "/kb-objects/{pipelineId}/all",
                "/kb-objects/{pipelineId}/roles",
                "/synonyms/{pipelineId}/by-name/{name}",
                "/kb-events/{pipelineId}/by-term/{term}",
                "/kb-events/{pipelineId}",
                "/kb-events/{pipelineId}/by-restriction",
                "/aligned-results/{pipelineId}",
                "/publications/by-pmids",
                "/kb-config",
                "/kb-config/{pipelineId}",
                "/find-roles",
                "/biological-objects/{pipelineId}",
                "/biological-objects/{pipelineId}/reset"
        );
        assertThat(methodPaths).doesNotContain("/synonyms/{pipelineId}");
    }

    @Test
    @DisplayName("Controller must expose all 22 annotated endpoint handler methods")
    void controllerShouldExposeAll22AnnotatedEndpoints() {
        long annotatedMethodCount = Arrays.stream(KnowledgeBaseController.class.getDeclaredMethods())
                .map(Method::getAnnotations)
                .filter(annotations -> Arrays.stream(annotations).anyMatch(Path.class::isInstance))
                .count();

        assertThat(annotatedMethodCount).isEqualTo(22);
    }
}
