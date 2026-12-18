package com.digitalmedia.rendering;

import com.digitalmedia.Decorator.MediaComponent;
import com.digitalmedia.assets.Asset;

/**
 * Supplies the edited (decorated) version of an asset, if the user edited it.
 *
 * The editing side of the application (Command + Decorator patterns) keeps one
 * decorator chain per asset. The renderer does not need to know where those
 * chains live; it only asks this resolver for them.
 */
@FunctionalInterface
public interface MediaEditResolver {

    /** @return the decorated media for the asset, or null when it was never edited. */
    MediaComponent editedMediaFor(Asset asset);

    /** Resolver for a composition with no edits at all. */
    MediaEditResolver NONE = asset -> null;
}
