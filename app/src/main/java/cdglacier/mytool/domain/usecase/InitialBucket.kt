package cdglacier.mytool.domain.usecase

object InitialBucket {

    val KANA_BUCKETS = listOf("あ", "か", "さ", "た", "な", "は", "ま", "や", "ら", "わ")
    val ALPHA_BUCKETS = ('A'..'Z').map { it.toString() }
    val OTHER_BUCKET = "#"

    val ALL: List<String> = KANA_BUCKETS + ALPHA_BUCKETS + OTHER_BUCKET

    fun of(label: String): String {
        val first = label.trim().firstOrNull() ?: return OTHER_BUCKET
        val normalized = toHiragana(first)
        return when {
            normalized in 'あ'..'お' -> "あ"
            normalized in 'か'..'ご' -> "か"
            normalized in 'さ'..'ぞ' -> "さ"
            normalized in 'た'..'ど' -> "た"
            normalized in 'な'..'の' -> "な"
            normalized in 'は'..'ぽ' -> "は"
            normalized in 'ま'..'も' -> "ま"
            normalized in 'や'..'よ' -> "や"
            normalized in 'ら'..'ろ' -> "ら"
            normalized in 'わ'..'ん' -> "わ"
            first.uppercaseChar() in 'A'..'Z' -> first.uppercaseChar().toString()
            else -> OTHER_BUCKET
        }
    }

    private fun toHiragana(c: Char): Char =
        if (c in 'ァ'..'ヶ') (c.code - 0x60).toChar() else c
}
