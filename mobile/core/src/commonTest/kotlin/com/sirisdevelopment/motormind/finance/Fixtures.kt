package com.sirisdevelopment.motormind.finance

/** APR assumption for loan and deal tests: a flat "6%" from a test source. */
val aprAssumption = Assumption("apr.test", "test", "6%", "test", ASSUMPTIONS_REVIEWED_ON)

/** Money-factor assumption matching the worked lease example's 0.00125. */
val moneyFactorAssumption = Assumption("lease.mf", "test", "0.00125", "test", ASSUMPTIONS_REVIEWED_ON)

/** Trade-in value assumption: the person typed the number in. */
val tradeValueAssumption = Assumption("trade.value", "test", "user", "user", ASSUMPTIONS_REVIEWED_ON)
