package com.porterdemo.utils

import com.porterdemo.model.*
import java.util.UUID
import kotlin.random.Random

object DemoDataGenerator {

    private val pickupAddresses = listOf(
        "12, MG Road, Bangalore" to Pair(12.9716, 77.5946),
        "45, Connaught Place, Delhi" to Pair(28.6289, 77.2065),
        "8, Marine Drive, Mumbai" to Pair(18.9440, 72.8235),
        "22, Park Street, Kolkata" to Pair(22.5520, 88.3510),
        "3, Anna Salai, Chennai" to Pair(13.0524, 80.2551),
        "77, Banjara Hills, Hyderabad" to Pair(17.4157, 78.4481),
        "15, FC Road, Pune" to Pair(18.5308, 73.8480),
        "9, CG Road, Ahmedabad" to Pair(23.0225, 72.5714),
        "33, MG Road, Kochi" to Pair(9.9312, 76.2673),
        "56, Residency Road, Bangalore" to Pair(12.9639, 77.6099)
    )

    private val dropAddresses = listOf(
        "Whitefield, Bangalore" to Pair(12.9698, 77.7499),
        "Gurgaon Sector 29, Delhi NCR" to Pair(28.4744, 77.0688),
        "Andheri West, Mumbai" to Pair(19.1197, 72.8464),
        "Salt Lake City, Kolkata" to Pair(22.5809, 88.4194),
        "Velachery, Chennai" to Pair(12.9789, 80.2189),
        "HITEC City, Hyderabad" to Pair(17.4472, 78.3796),
        "Viman Nagar, Pune" to Pair(18.5679, 73.9143),
        "Satellite, Ahmedabad" to Pair(23.0340, 72.5077),
        "Edapally, Kochi" to Pair(10.0261, 76.3083),
        "Electronic City, Bangalore" to Pair(12.8458, 77.6619)
    )

    private val customerNames = listOf(
        "Rahul Sharma", "Priya Patel", "Arjun Singh",
        "Kavya Nair", "Vikram Reddy", "Ananya Gupta",
        "Rohan Joshi", "Sneha Iyer", "Aditya Kumar",
        "Pooja Mehta", "Deepak Yadav", "Riya Desai",
        "Karan Malhotra", "Divya Krishnan", "Suresh Babu"
    )

    private val packageCategories = listOf(
        "Electronics", "Clothing", "Books", "Food",
        "Medicine", "Documents", "Furniture", "Gifts",
        "Cosmetics", "Sports Equipment"
    )

    fun generateJobs(count: Int = 50): List<DeliveryJob> {
        return (0 until count).map { index ->
            val pickupIndex = Random.nextInt(pickupAddresses.size)
            val dropIndex = Random.nextInt(dropAddresses.size)
            val pickup = pickupAddresses[pickupIndex]
            val drop = dropAddresses[dropIndex]
            val distance = (Random.nextDouble(2.0, 25.0) * 10).toLong() / 10.0
            val time = (distance * 4 + Random.nextInt(5, 15)).toInt()
            val price = (distance * Random.nextDouble(18.0, 35.0)).toLong().toDouble()
            val status = if (index < 3) JobStatus.AVAILABLE
            else if (index < 5) JobStatus.DELIVERED
            else if (index < 7) JobStatus.CANCELLED
            else JobStatus.AVAILABLE

            DeliveryJob(
                id = "job_${UUID.randomUUID().toString().take(8)}",
                jobNumber = "PRD${100000 + index}",
                status = status,
                pickupContactName = customerNames.random(),
                pickupPhone = "+91 ${Random.nextLong(7000000000, 9999999999)}",
                pickupAddress = pickup.first,
                pickupLat = pickup.second.first + Random.nextDouble(-0.01, 0.01),
                pickupLng = pickup.second.second + Random.nextDouble(-0.01, 0.01),
                pickupLandmark = "Near ${listOf("Metro Station", "Mall", "Hospital", "School", "Park").random()}",
                dropContactName = customerNames.random(),
                dropPhone = "+91 ${Random.nextLong(7000000000, 9999999999)}",
                dropAddress = drop.first,
                dropLat = drop.second.first + Random.nextDouble(-0.01, 0.01),
                dropLng = drop.second.second + Random.nextDouble(-0.01, 0.01),
                dropLandmark = "Near ${listOf("Apartment", "Office", "Complex", "Tower", "Building").random()}",
                distanceKm = distance,
                estimatedMinutes = time,
                deliveryPrice = price,
                packageType = PackageType.values().random(),
                vehicleType = listOf(VehicleType.BIKE, VehicleType.AUTO, VehicleType.CAR).random(),
                packageWeight = (Random.nextDouble(0.5, 15.0) * 10).toLong() / 10.0,
                packageSize = PackageSize.values().random(),
                packageCategory = packageCategories.random(),
                isFragile = Random.nextBoolean(),
                customerRating = (Random.nextDouble(3.5, 5.0) * 10).toInt() / 10.0f,
                customerName = customerNames.random(),
                instructions = listOf(
                    "Please handle with care",
                    "Ring the bell twice",
                    "Call before arriving",
                    "Leave at the door",
                    ""
                ).random(),
                qrCode = "PKG${100000 + index}",
                paymentMethod = listOf("Cash", "Online", "Wallet").random(),
                isPrepaid = Random.nextBoolean(),
                createdAt = System.currentTimeMillis() - Random.nextLong(0, 86400000L * 7),
                deliveredAt = if (status == JobStatus.DELIVERED)
                    System.currentTimeMillis() - Random.nextLong(0, 86400000L) else null
            )
        }
    }

    fun generateTransactions(count: Int = 30): List<Transaction> {
        val types = listOf(
            TransactionType.CREDIT to "Delivery Payment",
            TransactionType.CREDIT to "Job Completed",
            TransactionType.BONUS to "Performance Bonus",
            TransactionType.DEBIT to "Commission Deducted",
            TransactionType.WITHDRAWAL to "Wallet Withdrawal",
            TransactionType.BONUS to "Weekly Bonus",
            TransactionType.REFUND to "Order Refund"
        )
        return (0 until count).map { index ->
            val (type, desc) = types.random()
            val amount = when (type) {
                TransactionType.CREDIT -> Random.nextDouble(150.0, 800.0)
                TransactionType.BONUS -> Random.nextDouble(50.0, 300.0)
                TransactionType.DEBIT -> Random.nextDouble(20.0, 100.0)
                TransactionType.WITHDRAWAL -> Random.nextDouble(500.0, 2000.0)
                else -> Random.nextDouble(50.0, 200.0)
            }
            Transaction(
                id = "txn_${UUID.randomUUID().toString().take(8)}",
                type = type,
                amount = (amount * 100).toLong() / 100.0,
                description = desc,
                jobNumber = if (type == TransactionType.CREDIT) "PRD${100000 + index}" else null,
                status = TransactionStatus.COMPLETED,
                paymentMethod = listOf("Cash", "UPI", "Bank Transfer").random(),
                createdAt = System.currentTimeMillis() - Random.nextLong(0, 86400000L * 30),
                referenceNumber = "REF${System.currentTimeMillis().toString().takeLast(8)}"
            )
        }
    }

    fun generateNotifications(count: Int = 20): List<AppNotification> {
        val notifData = listOf(
            NotificationType.DELIVERY_ASSIGNED to Pair(
                "New Delivery Assigned!",
                "You have a new delivery from MG Road to Whitefield. ₹350 earnings."
            ),
            NotificationType.PAYMENT_RECEIVED to Pair(
                "Payment Received",
                "₹450 has been credited to your wallet for job PRD100045."
            ),
            NotificationType.DELIVERY_COMPLETED to Pair(
                "Delivery Completed",
                "Great job! Your delivery to Andheri was rated 5 stars."
            ),
            NotificationType.OFFER to Pair(
                "Special Offer!",
                "Complete 5 deliveries today and earn ₹200 bonus."
            ),
            NotificationType.PROMOTION to Pair(
                "Weekend Promotion",
                "Double earnings this weekend! Accept more jobs to maximize income."
            ),
            NotificationType.RATING_RECEIVED to Pair(
                "New Rating Received",
                "Priya Patel gave you a 5-star rating. Keep it up!"
            ),
            NotificationType.BONUS_CREDITED to Pair(
                "Bonus Credited!",
                "₹150 performance bonus has been added to your wallet."
            ),
            NotificationType.SYSTEM to Pair(
                "App Update Available",
                "New version 2.1.0 is available with improved features."
            )
        )
        return (0 until count).map {
            val (type, titleMsg) = notifData.random()
            AppNotification(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                type = type,
                title = titleMsg.first,
                message = titleMsg.second,
                isRead = Random.nextBoolean(),
                createdAt = System.currentTimeMillis() - Random.nextLong(0, 86400000L * 7)
            )
        }
    }

    fun generateChatMessages(jobId: String, count: Int = 20): List<ChatMessage> {
        val driverMessages = listOf(
            "I am on my way to pick up the package.",
            "Reached the pickup location.",
            "Package picked up successfully.",
            "I will reach in 10 minutes.",
            "Please be available at the door.",
            "Delivery is on the way.",
            "Can you share the gate code?",
            "I am outside your building.",
            "Package delivered. Thank you!",
            "Please confirm the delivery."
        )
        val customerMessages = listOf(
            "Okay, I will be ready.",
            "The gate code is 1234.",
            "Please handle with care, it's fragile.",
            "How long will it take?",
            "I am at home, you can come.",
            "Thank you for the quick delivery!",
            "Received the package.",
            "Please ring the bell.",
            "I'll be back in 5 minutes.",
            "Can you wait for 2 minutes?"
        )
        val now = System.currentTimeMillis()
        return (0 until count).mapIndexed { index, _ ->
            val isDriver = index % 2 == 0
            ChatMessage(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                jobId = jobId,
                senderId = if (isDriver) "user_001" else "customer_001",
                senderName = if (isDriver) "You" else customerNames.random(),
                receiverId = if (isDriver) "customer_001" else "user_001",
                message = if (isDriver) driverMessages.random() else customerMessages.random(),
                messageType = MessageType.TEXT,
                isRead = index < count - 2,
                isDelivered = true,
                timestamp = now - ((count - index) * 120000L)
            )
        }
    }

    fun generateEarningStats(): EarningStats {
        val dailyData = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").mapIndexed { i, day ->
            DailyEarning(
                day = day,
                amount = Random.nextDouble(500.0, 2500.0),
                trips = Random.nextInt(3, 15)
            )
        }
        val weeklyData = (1..4).map { week ->
            WeeklyEarning(
                week = "Week $week",
                amount = Random.nextDouble(3000.0, 12000.0),
                trips = Random.nextInt(20, 80)
            )
        }
        return EarningStats(
            todayEarnings = 1250.0,
            weeklyEarnings = 8750.0,
            monthlyEarnings = 34500.0,
            totalEarnings = 125000.0,
            todayDeliveries = 5,
            weeklyDeliveries = 38,
            monthlyDeliveries = 142,
            totalDeliveries = 587,
            pendingDeliveries = 2,
            averageRating = 4.8f,
            totalDistanceKm = 12450.0,
            dailyEarningsChart = dailyData,
            weeklyEarningsChart = weeklyData
        )
    }

    fun generateDemoUser(): User {
        return User(
            id = "user_001",
            name = "Rajesh Kumar",
            phone = "+91 9876543210",
            email = "rajesh.kumar@email.com",
            profileImageUrl = "",
            vehicleType = "Bike",
            vehicleNumber = "KA 01 AB 1234",
            licenseNumber = "KA0120210012345",
            rating = 4.8f,
            totalDeliveries = 587,
            isOnDuty = false,
            walletBalance = 2450.75,
            city = "Bangalore",
            state = "Karnataka",
            isVerified = true,
            joinedDate = System.currentTimeMillis() - (365L * 24 * 60 * 60 * 1000)
        )
    }
}