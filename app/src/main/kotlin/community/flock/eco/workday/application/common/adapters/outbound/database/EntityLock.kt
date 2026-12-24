package community.flock.eco.workday.application.common.adapters.outbound.database

import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType

/**
 * [entity] as the database has it now, with its row locked until the end of the transaction, so
 * that nobody changes it between reading the old state for the audit trail and saving the new one.
 *
 * First the lock, which waits for someone else who is changing it, then the state they left. The
 * lock is on the row of the entity alone: PostgreSQL refuses to lock what an outer join brings along.
 */
fun <E : Any> EntityManager.locked(entity: E): E =
    entity.also {
        lock(it, LockModeType.PESSIMISTIC_WRITE)
        refresh(it)
    }
