#include <jni.h>
#include <math.h>

/* EMI calculation is implemented in C and called from Java through JNI. */
JNIEXPORT jdouble JNICALL
Java_com_yuvrajbank_app_MainActivity_calculateEmiC(
        JNIEnv *env, jobject thiz, jdouble principal,
        jdouble annual_rate, jint months) {
    (void)env;
    (void)thiz;
    if (principal <= 0.0 || annual_rate < 0.0 || months <= 0) return -1.0;
    double monthly_rate = annual_rate / 1200.0;
    if (monthly_rate == 0.0) return principal / months;
    double factor = pow(1.0 + monthly_rate, months);
    return principal * monthly_rate * factor / (factor - 1.0);
}
