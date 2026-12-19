package net.sbo.mod.utils.data.configs.mining

/**
 * Powder gains confirmed by server chat messages. Totals are separated by powder type.
 */
@Suppress("ConstructorPropertyCouldBeVal")
data class MiningPowderData(
    var mithrilTotal: Long = 0L,
    var gemstoneTotal: Long = 0L,
    var mithrilSession: Long = 0L,
    var gemstoneSession: Long = 0L,
)
