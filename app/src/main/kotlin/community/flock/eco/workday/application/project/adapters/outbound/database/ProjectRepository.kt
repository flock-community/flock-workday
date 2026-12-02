package community.flock.eco.workday.application.project.adapters.outbound.database

import community.flock.eco.workday.application.project.adapters.outbound.database.model.Project
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ProjectRepository : JpaRepository<Project, Long> {
    fun findByCode(code: String): Project?

    fun deleteByCode(code: String)
}
