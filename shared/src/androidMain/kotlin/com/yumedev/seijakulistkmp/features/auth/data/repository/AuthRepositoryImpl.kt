package com.yumedev.seijakulistkmp.features.auth.data.repository

import android.content.Context
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.data.helper.GoogleSignInHelper
import com.yumedev.seijakulistkmp.features.auth.data.mapper.toAuthUser
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthUser
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseNetworkException
import dev.gitlive.firebase.FirebaseTooManyRequestsException
import dev.gitlive.firebase.auth.EmailAuthProvider
import dev.gitlive.firebase.auth.FirebaseAuthRecentLoginRequiredException
import dev.gitlive.firebase.auth.FirebaseAuthException
import dev.gitlive.firebase.auth.GoogleAuthProvider
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val context: Context,
    private val webClientId: String
) : AuthRepository {

    private val auth = Firebase.auth
    private val googleSignInHelper = GoogleSignInHelper()

    override suspend fun signInWithEmail(email: String, password: String): Result<AuthUser> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password)
            val user = authResult.user ?: return Result.Failure(AuthError.UserNotFound())

            if (!user.isEmailVerified) {
                return Result.Failure(AuthError.EmailNotVerified())
            }

            Result.Success(user.toAuthUser())
        } catch (e: FirebaseAuthException) {
            Result.Failure(mapFirebaseException(e))
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Unknown error"))
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): Result<AuthUser> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password)
            val user = authResult.user ?: return Result.Failure(AuthError.Unknown("Failed to create user"))

            // Send email verification automatically after signup
            try {
                user.sendEmailVerification()
            } catch (e: Exception) {
                // Log but don't fail signup if verification email fails to send
                // User can request it again later
            }

            Result.Success(user.toAuthUser())
        } catch (e: FirebaseAuthException) {
            Result.Failure(mapFirebaseException(e))
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Unknown error"))
        }
    }

    override suspend fun signInWithGoogle(activityContext: Any?): Result<AuthUser> {
        val contextToUse = (activityContext as? Context) ?: context
        val tokenResult = googleSignInHelper.getGoogleIdToken(contextToUse, webClientId)

        return when (tokenResult) {
            is Result.Success -> {
                try {
                    val credential = GoogleAuthProvider.credential(tokenResult.data, null)
                    val authResult = auth.signInWithCredential(credential)
                    val user = authResult.user ?: return Result.Failure(AuthError.GoogleSignInFailed("Failed to get user"))
                    Result.Success(user.toAuthUser())
                } catch (e: FirebaseAuthException) {
                    Result.Failure(mapFirebaseException(e))
                } catch (e: Exception) {
                    Result.Failure(AuthError.Unknown(e.message ?: "Unknown error"))
                }
            }
            is Result.Failure -> Result.Failure(tokenResult.exception as? AuthError ?: AuthError.Unknown(tokenResult.exception.message ?: "Google sign-in failed"))
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            auth.signOut()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Failed to sign out"))
        }
    }

    override fun getCurrentUser(): Flow<AuthUser?> {
        return auth.authStateChanged.map { firebaseUser ->
            firebaseUser?.toAuthUser()
        }
    }

    override suspend fun getCurrentUserSync(): AuthUser? {
        return auth.currentUser?.toAuthUser()
    }

    override fun isAuthenticated(): Flow<Boolean> {
        return auth.authStateChanged.map { it != null }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email)
            Result.Success(Unit)
        } catch (e: FirebaseAuthException) {
            Result.Failure(mapFirebaseException(e))
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Failed to send reset email"))
        }
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.Failure(AuthError.UserNotFound())
            user.sendEmailVerification()
            Result.Success(Unit)
        } catch (e: FirebaseAuthException) {
            Result.Failure(mapFirebaseException(e))
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Failed to send verification email"))
        }
    }

    override suspend fun reauthenticateWithPassword(password: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.Failure(AuthError.NotSignedIn())
            val email = user.email ?: return Result.Failure(AuthError.NotSignedIn())
            user.reauthenticate(EmailAuthProvider.credential(email, password))
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseTooManyRequestsException) {
            Result.Failure(AuthError.TooManyRequests())
        } catch (e: FirebaseNetworkException) {
            Result.Failure(AuthError.NetworkError())
        } catch (e: FirebaseAuthException) {
            Result.Failure(mapFirebaseException(e))
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Reauthentication failed"))
        }
    }

    override suspend fun reauthenticateWithGoogle(activityContext: Any?): Result<Unit> {
        val user = auth.currentUser ?: return Result.Failure(AuthError.NotSignedIn())
        val contextToUse = (activityContext as? Context) ?: context

        return when (val tokenResult = googleSignInHelper.getGoogleIdToken(contextToUse, webClientId)) {
            is Result.Success -> {
                try {
                    user.reauthenticate(GoogleAuthProvider.credential(tokenResult.data, null))
                    Result.Success(Unit)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: FirebaseTooManyRequestsException) {
                    Result.Failure(AuthError.TooManyRequests())
                } catch (e: FirebaseNetworkException) {
                    Result.Failure(AuthError.NetworkError())
                } catch (e: FirebaseAuthException) {
                    Result.Failure(mapFirebaseException(e))
                } catch (e: Exception) {
                    Result.Failure(AuthError.Unknown(e.message ?: "Reauthentication failed"))
                }
            }
            is Result.Failure -> Result.Failure(
                tokenResult.exception as? AuthError
                    ?: AuthError.GoogleSignInFailed(tokenResult.exception.message ?: "Google sign-in failed")
            )
        }
    }

    override suspend fun deleteCurrentUser(): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.Failure(AuthError.NotSignedIn())
            user.delete()
            googleSignInHelper.clearCredentialState(context)
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.Failure(AuthError.RequiresRecentLogin())
        } catch (e: FirebaseNetworkException) {
            Result.Failure(AuthError.NetworkError())
        } catch (e: FirebaseAuthException) {
            if (e.errorCode == "ERROR_USER_NOT_FOUND") {
                finishSessionOfMissingUser()
            } else {
                Result.Failure(mapFirebaseException(e))
            }
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Failed to delete account"))
        }
    }

    private suspend fun finishSessionOfMissingUser(): Result<Unit> {
        auth.signOut()
        googleSignInHelper.clearCredentialState(context)
        return Result.Success(Unit)
    }

    private fun mapFirebaseException(exception: FirebaseAuthException): AuthError {
        return when (exception.errorCode) {
            "ERROR_INVALID_EMAIL" -> AuthError.InvalidEmail()
            "ERROR_WEAK_PASSWORD" -> AuthError.WeakPassword()
            "ERROR_EMAIL_ALREADY_IN_USE" -> AuthError.EmailAlreadyInUse()
            "ERROR_USER_NOT_FOUND" -> AuthError.UserNotFound()
            "ERROR_WRONG_PASSWORD" -> AuthError.WrongPassword()
            "ERROR_INVALID_CREDENTIAL" -> AuthError.WrongPassword()
            "ERROR_REQUIRES_RECENT_LOGIN" -> AuthError.RequiresRecentLogin()
            "ERROR_USER_MISMATCH" -> AuthError.UserMismatch()
            "ERROR_USER_DISABLED" -> AuthError.UserDisabled()
            "ERROR_TOO_MANY_REQUESTS" -> AuthError.TooManyRequests()
            "ERROR_NETWORK_REQUEST_FAILED" -> AuthError.NetworkError()
            else -> AuthError.Unknown(exception.message ?: "Unknown Firebase error")
        }
    }
}
