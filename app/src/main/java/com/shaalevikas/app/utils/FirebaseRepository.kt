package com.shaalevikas.app.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.shaalevikas.app.models.Need
import com.shaalevikas.app.models.Donation
import com.shaalevikas.app.models.User
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()



    val currentUserId: String? get() = auth.currentUser?.uid
    val isLoggedIn: Boolean get() = auth.currentUser != null

    suspend fun loginUser(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user?.uid ?: "")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerUser(
        email: String, password: String, name: String, city: String, role: String
    ): Result<String> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: return Result.failure(Exception("UID null"))
            val user = User(uid = uid, name = name, email = email, city = city, role = role)
            db.collection("users").document(uid).set(user).await()
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() = auth.signOut()

    // ─── User ────────────────────────────────────────────────────────────────

    suspend fun getCurrentUser(): Result<User> {
        val uid = currentUserId ?: return Result.failure(Exception("Not logged in"))
        return try {
            val doc = db.collection("users").document(uid).get().await()
            val user = doc.toObject(User::class.java) ?: return Result.failure(Exception("User not found"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Needs ───────────────────────────────────────────────────────────────

    suspend fun getNeeds(): Result<List<Need>> {
        return try {
            val snapshot = db.collection("needs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await()
            val needs = snapshot.documents.mapNotNull { it.toObject(Need::class.java) }
            Result.success(needs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getNeedById(id: String): Result<Need> {
        return try {
            val doc = db.collection("needs").document(id).get().await()
            val need = doc.toObject(Need::class.java) ?: return Result.failure(Exception("Not found"))
            Result.success(need)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addNeed(need: Need): Result<String> {
        return try {
            val ref = db.collection("needs").document()
            val withId = need.copy(id = ref.id)
            ref.set(withId).await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateNeed(need: Need): Result<Unit> {
        return try {
            db.collection("needs").document(need.id).set(need).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteNeed(id: String): Result<Unit> {
        return try {
            db.collection("needs").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Donations ─────────────────────────────────────────────────────────────

    suspend fun addDonation(donation: Donation): Result<String> {
        return try {
            val ref = db.collection("donations").document()
            val withId = donation.copy(id = ref.id)
            ref.set(withId).await()
            // Update fund total on the need
            val needRef = db.collection("needs").document(donation.needId)
            db.runTransaction { transaction ->
                val snap = transaction.get(needRef)
                val current = snap.getDouble("fundsCollected") ?: 0.0
                transaction.update(needRef, "fundsCollected", current + donation.amount)
                transaction.update(needRef, "updatedAt", System.currentTimeMillis())
            }.await()
            // Update donor stats
            val userRef = db.collection("users").document(donation.donorId)
            db.runTransaction { transaction ->
                val snap = transaction.get(userRef)
                val total = snap.getDouble("totalDonated") ?: 0.0
                val count = snap.getLong("donationCount") ?: 0L
                transaction.update(userRef, "totalDonated", total + donation.amount)
                transaction.update(userRef, "donationCount", count + 1)
            }.await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDonationsForNeed(needId: String): Result<List<Donation>> {
        return try {
            val snapshot = db.collection("donations")
                .whereEqualTo("needId", needId)
                .get().await()
            val donations = snapshot.documents.mapNotNull { it.toObject(Donation::class.java) }
                .sortedByDescending { it.createdAt }
            Result.success(donations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllDonors(): Result<List<User>> {
        return try {
            val snapshot = db.collection("users")
                .whereEqualTo("role", "Alumni")
                .get().await() // Removed orderBy to avoid index error
            val users = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
                .filter { it.donationCount > 0 }
                .sortedByDescending { it.totalDonated } // Sort locally
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Image upload ─────────────────────────────────────────────────────────

    suspend fun uploadImage(uri: android.net.Uri, path: String): Result<String> {
        return try {
            val ref = storage.reference.child(path)
            ref.putFile(uri).await()
            val url = ref.downloadUrl.await().toString()
            Result.success(url)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
