package com.bartixw.anymc.state

object RewindState {
    internal var onLaunchListener: () -> Unit = {}

    fun launchRewind() {
        onLaunchListener()
    }

    fun onLaunch(fn: () -> Unit) {
        onLaunchListener = fn
    }
}