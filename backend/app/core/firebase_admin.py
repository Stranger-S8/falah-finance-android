import os
import firebase_admin
from firebase_admin import credentials

_firebase_app = None

def get_firebase_app():
    """
    Initializes Firebase Admin exactly once and returns the app instance.
    Uses GOOGLE_APPLICATION_CREDENTIALS env var pointing to service account JSON.
    """
    global _firebase_app
    if _firebase_app is not None:
        return _firebase_app

    cred_path = os.getenv("GOOGLE_APPLICATION_CREDENTIALS")
    if not cred_path:
        raise RuntimeError("GOOGLE_APPLICATION_CREDENTIALS is not set (path to service account json).")

    cred = credentials.Certificate(cred_path)
    _firebase_app = firebase_admin.initialize_app(cred)
    return _firebase_app
