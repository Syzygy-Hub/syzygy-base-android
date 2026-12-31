package com.syzygyhub.base.storage

import com.syzygyhub.foundation.contracts.storage.StorageProvider

/**
 * Encrypted storage for secrets such as tokens and keys. It has its own type so that the container
 * can tell it apart from the plain [StorageProvider].
 */
class SecureStore(provider: StorageProvider) : StorageProvider by provider
