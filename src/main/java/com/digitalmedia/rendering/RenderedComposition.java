package com.digitalmedia.rendering;

import java.nio.file.Path;
import java.util.Map;

/**
 * Result of rendering one composition: the files that make up the finished
 * output (keyed by their path inside the export package) and a text report.
 */
public record RenderedComposition(Map<String, Path> files, String report,
                                  int frameCount, boolean hasAudio) { }
