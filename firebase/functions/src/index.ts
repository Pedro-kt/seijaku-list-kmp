import { initializeApp } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";
import { getStorage } from "firebase-admin/storage";
import * as functionsV1 from "firebase-functions/v1";
import { logger } from "firebase-functions";

initializeApp();

export const deleteUserData = functionsV1
  .runWith({
    timeoutSeconds: 300,
    memory: "256MB",
    failurePolicy: true,
    serviceAccount: "seijaku-list@appspot.gserviceaccount.com",
  })
  .auth.user()
  .onDelete(async (user) => {
    const uid = user.uid;
    const firestore = getFirestore();
    const bucket = getStorage().bucket();

    const results = await Promise.allSettled([
      firestore.recursiveDelete(firestore.collection("users").doc(uid)),
      bucket.deleteFiles({ prefix: `userProfiles/${uid}/`, force: true }),
    ]);

    const failures = results.filter(
      (result): result is PromiseRejectedResult => result.status === "rejected"
    );

    if (failures.length > 0) {
      failures.forEach((failure) =>
        logger.error("Failed to delete user data", { uid, reason: String(failure.reason) })
      );
      throw new Error(`User data deletion failed for ${uid}`);
    }

    logger.info("User data deleted", { uid });
  });
