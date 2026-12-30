package app.mmukhil.patches.reddit.swipe

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

private const val PAGER_CLASS =
    "Lcom/reddit/frontpage/presentation/listing/linkpager/refactor/PostDetailPagerViewModel;"

/**
 * Loads the posts of the screen that swipes between posts, when it opens and each time the post changes.
 * The class name is not obfuscated.
 */
internal object LoadPagerPostsFingerprint : Fingerprint(
    definingClass = PAGER_CLASS,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(PAGER_CLASS, "Ljava/lang/String;", "L"),
    filters = listOf(
        // Set when the screen opens.
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = PAGER_CLASS, type = "Z"),
        // Checked before loading the next page.
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, definingClass = PAGER_CLASS, type = "Z")
    )
)
