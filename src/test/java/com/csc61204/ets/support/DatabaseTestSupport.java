package com.csc61204.ets.support;

import com.csc61204.ets.repository.DatabaseManager;

/** Shared in-memory SQLite setup for integration tests. */
public abstract class DatabaseTestSupport {

    static {
        DatabaseManager.useInMemoryDatabaseForTests();
    }
}
