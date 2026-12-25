package com.syzygyhub.base.demo

import com.syzygyhub.foundation.contracts.network.NetworkClientProtocol

/** Release builds have no demo backend. */
fun demoBackend(): NetworkClientProtocol? = null
