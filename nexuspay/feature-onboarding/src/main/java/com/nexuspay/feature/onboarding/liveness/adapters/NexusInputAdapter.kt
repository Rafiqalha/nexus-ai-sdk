package com.nexuspay.feature.onboarding.liveness.adapters

import id.nexusai.sdk.NexusVerification

interface NexusInputAdapter {
    fun start(session: NexusVerification.ExecutionSession)
    fun stop()
    fun destroy()
}
