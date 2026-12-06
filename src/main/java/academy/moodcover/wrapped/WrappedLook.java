package academy.moodcover.wrapped;

import academy.moodcover.config.WrappedGradient;
import academy.moodcover.config.WrappedLayout;
import java.util.Objects;

public record WrappedLook(WrappedLayout layout, WrappedGradient gradient, WrappedParams params) {

    public static final WrappedLook DEFAULT =
            new WrappedLook(WrappedLayout.AUTO, WrappedGradient.SPECTRAL, WrappedParams.DEFAULT);

    public WrappedLook {
        Objects.requireNonNull(layout, "layout");
        Objects.requireNonNull(gradient, "gradient");
        Objects.requireNonNull(params, "params");
    }

    public WrappedLook withLayout(WrappedLayout value) {
        return new WrappedLook(value, gradient, params);
    }

    public WrappedLook withGradient(WrappedGradient value) {
        return new WrappedLook(layout, value, params);
    }

    public WrappedLook withParams(WrappedParams value) {
        return new WrappedLook(layout, gradient, value);
    }
}
