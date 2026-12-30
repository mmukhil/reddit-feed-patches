package app.mmukhil.patches.reddit.popular

import app.mmukhil.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val LISTING_CLASS = "Lcom/reddit/domain/model/listing/Listing;"

/**
 * Opened posts find their neighbours in the saved pages of the feed they came from.
 *
 * Reddit saves each promoted post it has not cached as a page of its own, with no sort and no cursor.
 * If ads are removed from listings then that page is empty. The popular feed has no sort either,
 * so the empty page replaces the first page of the feed and opened posts have nothing to swipe to.
 *
 * A page with no posts and no next page has nothing worth saving, so it is skipped.
 */
@Suppress("unused")
val fixPopularPostSwipePatch = patch(
    name = "Fix swiping between Popular posts",
    description = "Fixes swiping to the next post not working for posts opened from Popular when ads are hidden.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        SaveFeedPageFingerprint.let {
            val (sortMatch, unitMatch) = it.instructionMatches
            val sortInstruction = sortMatch.getInstruction<TwoRegisterInstruction>()
            // Overwritten by the matched instruction, so it is free to use before it.
            val freeRegister = sortInstruction.registerA
            val thisRegister = sortInstruction.registerB
            val unitReference = unitMatch.getInstruction<ReferenceInstruction>().reference
            val linksField = "${it.originalClassDef.type}->\$links:$LISTING_CLASS"

            it.method.addInstructions(
                sortMatch.index,
                """
                    iget-object v$freeRegister, v$thisRegister, $linksField
                    invoke-virtual { v$freeRegister }, $LISTING_CLASS->getChildren()Ljava/util/List;
                    move-result-object v$freeRegister
                    invoke-interface { v$freeRegister }, Ljava/util/List;->isEmpty()Z
                    move-result v$freeRegister
                    if-eqz v$freeRegister, :save
                    iget-object v$freeRegister, v$thisRegister, $linksField
                    invoke-virtual { v$freeRegister }, $LISTING_CLASS->getAfter()Ljava/lang/String;
                    move-result-object v$freeRegister
                    if-nez v$freeRegister, :save
                    sget-object v$freeRegister, $unitReference
                    return-object v$freeRegister
                    :save
                    nop
                """
            )
        }
    }
}
