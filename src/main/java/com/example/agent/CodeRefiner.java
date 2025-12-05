/*
 * Copyright 2025 Google LLC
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
package com.example.agent;

import com.example.agent.util.EnvLoader;
import com.google.adk.agents.LlmAgent;
import com.google.adk.agents.LoopAgent;
import com.google.adk.agents.SequentialAgent;
import com.google.adk.tools.ExitLoopTool;
import com.google.adk.web.AdkWebServer;

/**
 * CodeRefiner demonstrates the LoopAgent pattern for iterative refinement.
 *
 * This workflow showcases a "generate → review → refine" cycle where:
 * 1. Code Generator - Writes initial Python code based on user request
 * 2. Code Reviewer - Reviews code for correctness, style, and bugs
 *    - If perfect: calls exit_loop tool to end iteration
 *    - If needs work: provides feedback for next iteration
 * 3. Loop continues until code is approved or maxIterations reached
 * 4. Final Presenter - Displays the polished, reviewed code
 *
 * Key Concepts:
 * - {feedback?} syntax: Injects feedback if available, empty string on first iteration
 * - maxIterations(3): Safety net to prevent infinite loops
 * - ExitLoopTool: Built-in tool that reviewer calls to stop the loop
 * - outputKey: Shares state between agents (generated_code, feedback)
 *
 * This pattern mimics human development workflows and produces higher quality
 * results than single-pass generation.
 */
public class CodeRefiner {

    public static void main(String[] args) {
        // Load environment variables from .env file
        EnvLoader.loadEnv();

        // Define the Code Generator Agent - writes and refines Python code
        var codeGenerator = LlmAgent.builder()
            .name("code-generator")
            .description("Writes and refines code based on a request and feedback.")
            .instruction("""
                Your role is to write a Python function based on the user's request.
                In the first turn, write the initial version of the code.
                In subsequent turns, you will receive feedback on your code.
                Your task is to refine the code based on this feedback.
                
                Previous feedback (if any):
                {feedback?}
                """)
            .model("gemini-2.5-flash")
            .outputKey("generated_code")
            .build();

        // Define the Code Reviewer Agent - reviews code and decides next step
        var codeReviewer = LlmAgent.builder()
            .name("code-reviewer")
            .description("Reviews code and decides if it's complete or needs more work.")
            .instruction("""
                Your role is to act as a senior code reviewer.
                Analyze the provided Python code for correctness, style, and potential bugs.
                
                Code to review:
                {generated_code}
                
                If the code is perfect and meets the user's request,
                you MUST call the `exit_loop` tool.
                
                Otherwise, provide constructive feedback for the code-generator to improve the code.
                """)
            .model("gemini-2.5-flash")
            .outputKey("feedback")
            .tools(ExitLoopTool.INSTANCE)
            .build();

        // Define the Loop Agent - iteratively generates and reviews code
        var codeRefinerLoop = LoopAgent.builder()
            .name("code-refiner-loop")
            .description("Iteratively generates and reviews code until it is correct.")
            .subAgents(
                codeGenerator,
                codeReviewer
            )
            .maxIterations(3) // Safety net to prevent infinite loops
            .build();

        // Define the Final Presenter Agent - displays the polished code
        var finalPresenter = LlmAgent.builder()
            .name("final-presenter")
            .description("Presents the final, accepted code to the user.")
            .instruction("""
                The code has been successfully generated and reviewed.
                Present the final version of the code to the user in a clear format.
                
                Final Code:
                {generated_code}
                """)
            .model("gemini-2.5-flash")
            .build();

        // Start the Web UI with the complete sequential workflow
        AdkWebServer.start(SequentialAgent.builder()
            .name("code-refiner-assistant")
            .description("Manages the full code generation and refinement process.")
            .subAgents(
                codeRefinerLoop,
                finalPresenter)
            .build());
    }
}

