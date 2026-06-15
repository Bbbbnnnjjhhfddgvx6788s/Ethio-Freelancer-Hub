package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import android.util.Log

class ProjectRepository(private val database: AppDatabase) {
    private val freelancerDao = database.freelancerDao()
    private val clientDao = database.clientDao()
    private val jobDao = database.jobDao()
    private val applicationDao = database.applicationDao()
    private val milestoneDao = database.milestoneDao()

    val allFreelancers: Flow<List<Freelancer>> = freelancerDao.getAllFreelancersFlow()
    val allClients: Flow<List<Client>> = clientDao.getAllClientsFlow()
    val allJobs: Flow<List<Job>> = jobDao.getAllJobsFlow()
    val allApplications: Flow<List<JobApplication>> = applicationDao.getAllApplicationsFlow()
    val allMilestones: Flow<List<Milestone>> = milestoneDao.getAllMilestonesFlow()

    suspend fun getFreelancerById(id: Int): Freelancer? = freelancerDao.getFreelancerById(id)
    suspend fun insertFreelancer(freelancer: Freelancer): Long = freelancerDao.insertFreelancer(freelancer)
    suspend fun updateFreelancer(freelancer: Freelancer) = freelancerDao.updateFreelancer(freelancer)
    suspend fun deleteFreelancer(id: Int) = freelancerDao.deleteFreelancer(id)

    suspend fun getClientById(id: Int): Client? = clientDao.getClientById(id)
    suspend fun insertClient(client: Client): Long = clientDao.insertClient(client)

    fun getJobsByClientId(clientId: Int): Flow<List<Job>> = jobDao.getJobsByClientFlow(clientId)
    suspend fun getJobById(id: Int): Job? = jobDao.getJobById(id)
    suspend fun insertJob(job: Job): Long = jobDao.insertJob(job)
    suspend fun deleteJob(id: Int) = jobDao.deleteJob(id)

    fun getApplicationsForJob(jobId: Int): Flow<List<JobApplication>> = applicationDao.getApplicationsForJobFlow(jobId)
    fun getApplicationsByFreelancer(freelancerId: Int): Flow<List<JobApplication>> = applicationDao.getApplicationsByFreelancerFlow(freelancerId)
    suspend fun insertApplication(application: JobApplication): Long = applicationDao.insertApplication(application)
    suspend fun updateApplication(application: JobApplication) = applicationDao.updateApplication(application)

    fun getMilestonesByJob(jobId: Int): Flow<List<Milestone>> = milestoneDao.getMilestonesForJobFlow(jobId)
    suspend fun insertMilestone(milestone: Milestone): Long = milestoneDao.insertMilestone(milestone)
    suspend fun updateMilestone(milestone: Milestone) = milestoneDao.updateMilestone(milestone)
    suspend fun deleteMilestonesForJob(jobId: Int) = milestoneDao.deleteMilestonesForJob(jobId)

    suspend fun seedDatabase() {
        val currentJobsList = allJobs.firstOrNull() ?: emptyList()
        if (currentJobsList.isEmpty()) {
            Log.d("ProjectRepository", "Seeding initial data...")
            
            // Seed Clients
            val clientId1 = clientDao.insertClient(Client(
                companyName = "Safaricom Ethiopia",
                email = "careers@safaricom.et",
                logoText = "SE",
                industry = "Telecommunications",
                location = "Addis Ababa / Remote",
                subscriptionTier = "Platinum"
            )).toInt()

            val clientId2 = clientDao.insertClient(Client(
                companyName = "GlobalTech SaaS",
                email = "hire@globaltech.io",
                logoText = "GT",
                industry = "Software Platform",
                location = "San Francisco / Remote",
                subscriptionTier = "Gold"
            )).toInt()

            val clientId3 = clientDao.insertClient(Client(
                companyName = "Gebeya Talent",
                email = "talent@gebeya.com",
                logoText = "GB",
                industry = "Talent Outsourcing",
                location = "Nairobi / Addis / Remote",
                subscriptionTier = "Standard"
            )).toInt()

            // Seed Freelancers (Experienced Ethiopian Talents)
            val freelancerId1 = freelancerDao.insertFreelancer(Freelancer(
                fullName = "Abebe Kebede",
                email = "abebe.kebede@gmail.com",
                bio = "Senior Mobile Engineer specializing in Android, Jetpack Compose, and Kotlin Coroutines. Passionate about beautiful interfaces and offline-first database architectures.",
                portfolioUrl = "github.com/abebe-dev",
                originalResume = "Abebe Kebede\nEmail: abebe.kebede@gmail.com\nExperience: 5 years as Android Developer at various African tech firms. Certified Jetpack Compose developer. Skills: Kotlin, Android SDK, Compose, Coroutines, Room DB, Retrofit, Git, Dagger Hilt.",
                parsedSkills = "Kotlin, Android Compose, Room DB, Retrofit, Coroutines, Git",
                isVetted = true,
                vettingScore = 9,
                vettedHardSkills = "Kotlin, Jetpack Compose, Room Database, Retrofit, Architecture",
                vettedSoftSkills = "Leadership, Code Reviews, Communication, Problem Solving, Autonomy",
                vettingSummary = "Abebe is an exceptionally skilled Android developer with 5+ years of practical corporate experience in Africa. His clean codebase skills and fluency in Jetpack Compose make him a premium remote candidate. He exhibits high independence and strong verbal skills.",
                avatarSeed = "avatar_1"
            )).toInt()

            val freelancerId2 = freelancerDao.insertFreelancer(Freelancer(
                fullName = "Saba Haile",
                email = "saba@haile.dev",
                bio = "Full Stack Web Engineer focused on Next.js, React, Node.js, and cloud systems. Deep knowledge of SQL databases, Prisma ORM, and automated CI/CD pipelines.",
                portfolioUrl = "saba.haile.dev",
                originalResume = "Saba Haile\nEmail: saba@haile.dev\nExperience: 3 years building cloud-hosted SaaS portals. Experienced in Server Actions, Prisma, Tailwind CSS, PostgreSQL, and AWS deployment. Strong advocate for type-safe software.",
                parsedSkills = "TypeScript, Next.js, Tailwind CSS, PostgreSQL, Node.js, Prisma",
                isVetted = true,
                vettingScore = 8,
                vettedHardSkills = "Next.js, TypeScript, PostgreSQL, Prisma, Tailwind CSS",
                vettedSoftSkills = "Logical Analysis, Critical Thinking, Attention to Detail, Iterative Prototyping",
                vettingSummary = "Saba is a stellar Next.js Full-Stack developer based in Addis Ababa. She is well-versed in complex PostgreSQL design and API optimization. Her ability to build beautiful styled UIs with Tailwind is top-tier.",
                avatarSeed = "avatar_2"
            )).toInt()

            val freelancerId3 = freelancerDao.insertFreelancer(Freelancer(
                fullName = "Naod Tadesse",
                email = "naod.t@outlook.com",
                bio = "Fast-learning junior developer specializing in Frontend technologies, CSS animations, Tailwind, React, and Figma design translation.",
                portfolioUrl = "figma.com/@naod",
                originalResume = "Naod Tadesse\nEmail: naod.t@outlook.com\nSkills: HTML5, CSS3, JavaScript, TailwindCSS, Figma, React container designs. Looking for solid junior opportunities.",
                parsedSkills = "Tailwind CSS, React, Figma, Javascript",
                isVetted = false,
                avatarSeed = "avatar_3"
            )).toInt()

            // Seed Job Posts
            val jobId1 = jobDao.insertJob(Job(
                clientId = clientId1,
                companyName = "Safaricom Ethiopia",
                title = "Senior Mobile Engineer (Android/Compose)",
                description = "We are looking for an expert Android Mobile Engineer. You will join our digital products division to design core features in our consumer apps. Must have strong experience in Kotlin Coroutines, Room, Jetpack Compose, and clean architecture.",
                requiredSkills = "Kotlin, Jetpack Compose, Room Database, Retrofit, Architecture",
                salaryRange = "$3,500 - $5,000 / mo"
            )).toInt()

            val jobId2 = jobDao.insertJob(Job(
                clientId = clientId2,
                companyName = "GlobalTech SaaS",
                title = "Next.js Full-Stack Architect",
                description = "Join our global SaaS development team. Responsible for state management, serverless backend functions, Prisma schemas, and writing type-safe TypeScript Next.js layouts. Must communicate fluently in English.",
                requiredSkills = "Next.js, TypeScript, PostgreSQL, Prisma, Tailwind CSS",
                salaryRange = "$4,000 - $6,500 / mo"
            )).toInt()

            val jobId3 = jobDao.insertJob(Job(
                clientId = clientId3,
                companyName = "Gebeya Talent",
                title = "Node.js API Specialist",
                description = "Looking for a remote engineer to design reliable high-throughput microservices. High fluency in Node.js, Express, databases, and message queues is required.",
                requiredSkills = "Node.js, PostgreSQL, REST APIs, Git",
                salaryRange = "$2,000 - $3,500 / mo"
            )).toInt()

            // Pre-seed some standard local applications & match stats to look amazing!
            applicationDao.insertApplication(JobApplication(
                jobId = jobId1,
                freelancerId = freelancerId1,
                status = "Highly Ranked",
                matchPercentage = 95,
                matchExplanation = "Abebe has direct experience in Kotlin, Jetpack Compose, Room database, and Retrofit which completely satisfies all Safaricom job requirements. His senior vetting score (9/10) reinforces his suitability."
            ))

            applicationDao.insertApplication(JobApplication(
                jobId = jobId2,
                freelancerId = freelancerId2,
                status = "Highly Ranked",
                matchPercentage = 92,
                matchExplanation = "Saba has precise hands-on knowledge in Next.js, Tailwind CSS, PostgreSQL, and Prisma. Her vetting summary explicitly mentions high-quality database schemas and Tailwind designs matching this role."
            ))

            // Pre-seed Milestones for Job 1
            milestoneDao.insertMilestone(Milestone(
                jobId = jobId1,
                title = "UI/UX & Scaffold Setup",
                budget = 1500.0,
                deadline = "Jul 15, 2026",
                status = "Completed",
                escrowStatus = "APPROVED"
            ))
            milestoneDao.insertMilestone(Milestone(
                jobId = jobId1,
                title = "Core Integration & Local Room DB",
                budget = 2000.0,
                deadline = "Aug 10, 2026",
                status = "In Progress",
                escrowStatus = "PENDING"
            ))
            milestoneDao.insertMilestone(Milestone(
                jobId = jobId1,
                title = "Gemini AI Smart Matching Deployment",
                budget = 1500.0,
                deadline = "Sep 05, 2026",
                status = "Not Started",
                escrowStatus = "PENDING"
            ))

            // Pre-seed Milestones for Job 2
            milestoneDao.insertMilestone(Milestone(
                jobId = jobId2,
                title = "Next.js Database Schema & Auth Setup",
                budget = 2000.0,
                deadline = "Jul 20, 2026",
                status = "Completed",
                escrowStatus = "APPROVED"
            ))
            milestoneDao.insertMilestone(Milestone(
                jobId = jobId2,
                title = "Gemini API Vetting Feature Integration",
                budget = 3000.0,
                deadline = "Aug 15, 2026",
                status = "Under Review",
                escrowStatus = "PENDING"
            ))

            // Pre-seed Milestones for Job 3
            milestoneDao.insertMilestone(Milestone(
                jobId = jobId3,
                title = "Express Core Setup & API Endpoints",
                budget = 2500.0,
                deadline = "Aug 01, 2026",
                status = "Not Started",
                escrowStatus = "PENDING"
            ))
        }
    }
}
