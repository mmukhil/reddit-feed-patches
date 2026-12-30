package app.mmukhil.patches.reddit.popular

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

/**
 * Saves a page of a feed to the `listing` table. The class name is not obfuscated.
 */
internal object SaveFeedPageFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/link/impl/data/datasource/DatabaseLinkDataSource\$saveFangornElements\$2;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        // First read after the coroutine state check.
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            name = "\$sort"
        ),
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            type = "Lkotlin/Unit;"
        )
    )
)
