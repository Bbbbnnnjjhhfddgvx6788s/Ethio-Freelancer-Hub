package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FreelancerDao {
    @Query("SELECT * FROM freelancers ORDER BY id DESC")
    fun getAllFreelancersFlow(): Flow<List<Freelancer>>

    @Query("SELECT * FROM freelancers WHERE id = :id")
    suspend fun getFreelancerById(id: Int): Freelancer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFreelancer(freelancer: Freelancer): Long

    @Update
    suspend fun updateFreelancer(freelancer: Freelancer)

    @Query("DELETE FROM freelancers WHERE id = :id")
    suspend fun deleteFreelancer(id: Int)
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients")
    fun getAllClientsFlow(): Flow<List<Client>>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getClientById(id: Int): Client?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: Client): Long
}

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs ORDER BY postedDate DESC")
    fun getAllJobsFlow(): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE clientId = :clientId ORDER BY postedDate DESC")
    fun getJobsByClientFlow(clientId: Int): Flow<List<Job>>

    @Query("SELECT * FROM jobs WHERE id = :id")
    suspend fun getJobById(id: Int): Job?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: Job): Long

    @Query("DELETE FROM jobs WHERE id = :id")
    suspend fun deleteJob(id: Int)
}

@Dao
interface ApplicationDao {
    @Query("SELECT * FROM applications ORDER BY appliedDate DESC")
    fun getAllApplicationsFlow(): Flow<List<JobApplication>>

    @Query("SELECT * FROM applications WHERE jobId = :jobId ORDER BY matchPercentage DESC")
    fun getApplicationsForJobFlow(jobId: Int): Flow<List<JobApplication>>

    @Query("SELECT * FROM applications WHERE freelancerId = :freelancerId ORDER BY appliedDate DESC")
    fun getApplicationsByFreelancerFlow(freelancerId: Int): Flow<List<JobApplication>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: JobApplication): Long

    @Update
    suspend fun updateApplication(application: JobApplication)
}

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestones ORDER BY id ASC")
    fun getAllMilestonesFlow(): Flow<List<Milestone>>

    @Query("SELECT * FROM milestones WHERE jobId = :jobId ORDER BY id ASC")
    fun getMilestonesForJobFlow(jobId: Int): Flow<List<Milestone>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: Milestone): Long

    @Update
    suspend fun updateMilestone(milestone: Milestone)

    @Query("DELETE FROM milestones WHERE jobId = :jobId")
    suspend fun deleteMilestonesForJob(jobId: Int)
}

