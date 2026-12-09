package run.halo.app.content;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;
import lombok.Builder;
import lombok.Data;
import org.springframework.util.Assert;
import run.halo.app.core.extension.content.Snapshot;

@Schema(description = "Full content reconstructed from a content snapshot and its base snapshot.")
@Data
@Builder
public class ContentWrapper {
    @Schema(description = "Name of the snapshot used to build this content.")
    private String snapshotName;

    @Schema(description = "Source text stored by the editor.")
    private String raw;

    @Schema(description = "Rendered HTML or normalized content derived from raw.")
    private String content;

    @Schema(description = "Editor/source format of the raw content, for example HTML or Markdown.")
    private String rawType;

    public static ContentWrapper patchSnapshot(Snapshot patchSnapshot, Snapshot baseSnapshot) {
        Assert.notNull(patchSnapshot, "The patchSnapshot must not be null.");
        Assert.notNull(baseSnapshot, "The baseSnapshot must not be null.");

        var patchSpec = patchSnapshot.getSpec();
        var baseSpec = baseSnapshot.getSpec();
        var patchName = patchSnapshot.getMetadata().getName();

        var builder = ContentWrapper.builder()
                .snapshotName(patchName)
                .rawType(patchSpec.getRawType());

        // A base snapshot already holds full content, so there is no diff to apply.
        if (Objects.equals(patchName, baseSnapshot.getMetadata().getName())) {
            return builder
                    .raw(patchSpec.getRawPatch())
                    .content(patchSpec.getContentPatch())
                    .build();
        }

        return builder
                .raw(PatchUtils.applyPatch(baseSpec.getRawPatch(), patchSpec.getRawPatch()))
                .content(PatchUtils.applyPatch(
                        baseSpec.getContentPatch(), patchSpec.getContentPatch()))
                .build();
    }
}
