# Migration Guide
## Migrating from v0.8.x (NexusKYC)
1. Replace `NexusKYC.start` with `NexusVerification.start`.
2. Replace `accepted` boolean check with `when (result.decision) { Decision.ACCEPT -> ... }`.
