package com.example.demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Controller showcasing JDK 8 patterns that differ from JDK 21.
 * This controller demonstrates code patterns that would be written differently
 * with newer Java versions.
 */
@RestController
@RequestMapping("/api/stream")
public class StreamController {

    private static final Logger logger = LoggerFactory.getLogger(StreamController.class);

    /**
     * Demonstrate Optional API usage (JDK 8 patterns).
     * GET /api/stream/optionals
     * 
     * JDK 8 patterns used here:
     * - Optional.orElse() / orElseGet()
     * - Optional.isPresent() + get()
     * - Optional.filter().map()
     * 
     * JDK 9+ improvements NOT available in JDK 8:
     * - Optional.or()
     * - Optional.ifPresentOrElse()
     * - Optional.stream()
     */
    @GetMapping("/optionals")
    public ResponseEntity<Map<String, Object>> demonstrateOptionals() {
        logger.debug("Demonstrating Optional patterns");
        
        Map<String, Object> response = new HashMap<>();
        
        // JDK 8 patterns
        Map<String, Object> jdk8Patterns = new HashMap<>();
        
        Optional<String> presentOptional = Optional.of("Hello World");
        Optional<String> emptyOptional = Optional.empty();
        
        // orElse - JDK 8
        jdk8Patterns.put("orElse", emptyOptional.orElse("default value"));
        
        // orElseGet - JDK 8
        jdk8Patterns.put("orElseGet", emptyOptional.orElseGet(() -> "computed default"));
        
        // isPresent - JDK 8
        jdk8Patterns.put("isPresent", presentOptional.isPresent());
        
        // filter - JDK 8
        Optional<String> filtered = presentOptional.filter(s -> s.length() > 5);
        jdk8Patterns.put("filter", filtered.orElse("not matching"));
        
        // map - JDK 8
        Optional<Integer> mapped = presentOptional.map(String::length);
        jdk8Patterns.put("map", mapped.orElse(0));
        
        // flatMap - JDK 8
        Optional<String> flatMapped = presentOptional
                .flatMap(s -> Optional.of(s.toUpperCase()));
        jdk8Patterns.put("flatMap", flatMapped.orElse(""));
        
        response.put("jdk8Patterns", jdk8Patterns);
        
        // What JDK 9+ would offer
        Map<String, String> jdk21Enhancements = new HashMap<>();
        jdk21Enhancements.put("or", "Would use Optional.or(() -> anotherOptional) in JDK 9+");
        jdk21Enhancements.put("ifPresentOrElse", "Would use Optional.ifPresentOrElse(action, emptyAction) in JDK 9+");
        jdk21Enhancements.put("stream", "Would use Optional.stream() for easier Stream integration in JDK 9+");
        jdk21Enhancements.put("isEmpty", "Would use Optional.isEmpty() in JDK 11+");
        
        response.put("jdk21Enhancements", jdk21Enhancements);
        response.put("notes", "This endpoint shows JDK 8 patterns that improve in JDK 9-21");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Demonstrate collection processing (JDK 8 patterns).
     * GET /api/stream/collections?size=10
     * 
     * JDK 8 patterns:
     * - Stream.collect(Collectors.toList())
     * - new ArrayList<>(Arrays.asList(...))
     * 
     * JDK 16+ improvements:
     * - Stream.toList() (returns immutable list)
     * - List.of() for immutable lists
     */
    @GetMapping("/collections")
    public ResponseEntity<Map<String, Object>> demonstrateCollections(
            @RequestParam(defaultValue = "10") int size) {
        
        logger.debug("Demonstrating collection patterns with size: {}", size);
        
        Map<String, Object> response = new HashMap<>();
        
        // JDK 8 pattern - IntStream with collect
        Map<String, Object> jdk8 = new HashMap<>();
        
        // Generate list using JDK 8 pattern
        List<Integer> numbers = IntStream.rangeClosed(1, size)
                .boxed()
                .collect(Collectors.toList()); // JDK 8 pattern, NOT .toList()
        
        jdk8.put("method", "stream().collect(Collectors.toList())");
        jdk8.put("result", numbers);
        response.put("jdk8", jdk8);
        
        // JDK 21 would use
        Map<String, Object> jdk21 = new HashMap<>();
        jdk21.put("method", "Would use stream().toList() in JDK 16+");
        jdk21.put("benefit", "More concise, returns immutable list");
        response.put("jdk21", jdk21);
        
        // Processing examples using JDK 8 patterns
        Map<String, Object> processing = new HashMap<>();
        
        // Filter - collect to list (JDK 8)
        List<Integer> evenNumbers = numbers.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
        processing.put("filtered", evenNumbers);
        
        // Map - collect to list (JDK 8)
        List<String> mappedStrings = numbers.stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
        processing.put("mapped", mappedStrings);
        
        // Reduce (JDK 8)
        int sum = numbers.stream()
                .reduce(0, Integer::sum);
        processing.put("reduced", sum);
        
        // Mutable list creation - JDK 8 pattern
        List<String> mutableList = new ArrayList<>(Arrays.asList("one", "two", "three"));
        mutableList.add("four");
        processing.put("mutableList", mutableList);
        
        // Joining (JDK 8)
        String joined = numbers.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        processing.put("joined", joined);
        
        // GroupingBy (JDK 8)
        Map<Boolean, List<Integer>> partitioned = numbers.stream()
                .collect(Collectors.partitioningBy(n -> n % 2 == 0));
        processing.put("partitioned", partitioned);
        
        response.put("processing", processing);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Demonstrate String API differences (JDK 8 vs 11+).
     * GET /api/stream/text
     * 
     * JDK 8 patterns:
     * - String concatenation with loops
     * - trim() for whitespace
     * - isEmpty() for empty check
     * 
     * JDK 11+ improvements:
     * - String.repeat()
     * - String.isBlank()
     * - String.strip(), stripLeading(), stripTrailing()
     * - String.lines()
     * - Text blocks (JDK 15+)
     */
    @GetMapping("/text")
    public ResponseEntity<Map<String, Object>> demonstrateText() {
        logger.debug("Demonstrating String patterns");
        
        Map<String, Object> response = new HashMap<>();
        
        // JDK 8 patterns
        Map<String, Object> jdk8 = new HashMap<>();
        
        // String repetition - JDK 8 pattern (loop)
        StringBuilder repeated = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i > 0) {
                repeated.append("-");
            }
            repeated.append("Ha");
        }
        jdk8.put("repeated", repeated.toString());
        
        // Whitespace handling - JDK 8 pattern
        String withSpaces = "   Hello World   ";
        jdk8.put("trimmed", withSpaces.trim());
        
        // Empty check - JDK 8 pattern
        String emptyString = "";
        String blankString = "   ";
        jdk8.put("isEmpty", emptyString.isEmpty());
        jdk8.put("isBlankWorkaround", blankString.trim().isEmpty()); // JDK 8 workaround for isBlank
        
        // Multi-line string - JDK 8 pattern (concatenation)
        String multiLine = """
                Line 1
                Line 2
                Line 3""";
        jdk8.put("multiLine", multiLine);
        
        // String format - works in all versions
        String formatted = "User %s has %d orders".formatted("john", 5);
        jdk8.put("formatted", formatted);
        
        response.put("jdk8", jdk8);
        
        // JDK 11+ improvements
        Map<String, String> jdk21 = new HashMap<>();
        jdk21.put("repeat", "Would use \"Ha-\".repeat(5) in JDK 11+");
        jdk21.put("isBlank", "Would use string.isBlank() in JDK 11+");
        jdk21.put("strip", "Would use string.strip() for Unicode-aware whitespace removal in JDK 11+");
        jdk21.put("lines", "Would use string.lines() to get Stream<String> in JDK 11+");
        jdk21.put("textBlocks", "Would use text blocks (triple quotes) in JDK 15+");
        jdk21.put("indent", "Would use string.indent(n) in JDK 12+");
        jdk21.put("transform", "Would use string.transform(fn) in JDK 12+");
        
        response.put("jdk21", jdk21);
        
        // Examples of what we're demonstrating
        Map<String, Object> examples = new HashMap<>();
        examples.put("repeatedResult", repeated.toString());
        examples.put("cleanedResult", withSpaces.trim());
        
        // Split and process - JDK 8 pattern
        String csvLine = "apple,banana,cherry,date";
        List<String> fruits = Arrays.stream(csvLine.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .collect(Collectors.toList());
        examples.put("splitAndProcessed", fruits);
        
        response.put("examples", examples);
        
        return ResponseEntity.ok(response);
    }
}
