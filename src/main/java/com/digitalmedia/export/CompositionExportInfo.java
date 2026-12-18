//bridging between the project's final composition (timeline) & export
package com.digitalmedia.export;

import com.digitalmedia.model.ProjectResource;
import com.digitalmedia.rendering.RenderPlan;

/**
 * What gets exported is the project's FINAL COMPOSITION, not its imported assets.
 *
 * It carries a {@link RenderPlan}: the flattened timeline (scenes, tracks,
 * layers and clips in order) with each clip's edits. Duration and size come
 * from that plan, so every export strategy (Social, Web, Archive) describes
 * the composition that will really be rendered.
 *
 * It extends ProjectExportInfo so existing code that works with project
 * exports keeps working.
 */
public class CompositionExportInfo extends ProjectExportInfo {

    private final RenderPlan plan;

    public CompositionExportInfo(ProjectResource project, RenderPlan plan) {
        super(project, requireContent(plan).getDurationSecondsCeil(),
                Math.max(plan.getSourceSizeMb(), 0.01));
        this.plan = plan;
    }

    private static RenderPlan requireContent(RenderPlan plan) {
        if (plan == null || plan.isEmpty())
            throw new IllegalArgumentException(
                    "The timeline is empty. Arrange media on the timeline before exporting.");
        return plan;
    }

    public RenderPlan getPlan() { return plan; }
}
