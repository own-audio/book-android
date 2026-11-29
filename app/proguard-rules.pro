# kotlinx.serialization keeps what it needs through its own consumer rules.

# R8 9.5 strengthens the Continuation parameter of this coroutines helper (behind take()) to
# ContinuationImpl in some builds and not in others, so two builds of the same commit differ and
# F-Droid can't match our APK. Kept unoptimized, it comes out the same every time.
-keep,allowshrinking,allowobfuscation class kotlinx.coroutines.flow.FlowKt__LimitKt {
    *** emitAbort$FlowKt__LimitKt(...);
}
