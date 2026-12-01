#include <jni.h>
#include <pty.h>
#include <unistd.h>
#include <fcntl.h>
#include <cstring>

extern "C" JNIEXPORT jint JNICALL
Java_com_ubuntubox_app_TerminalSession_createPty(
    JNIEnv* env, jobject, jstring cmd, jstring cwd) {
    const char* c = env->GetStringUTFChars(cmd, nullptr);
    const char* w = env->GetStringUTFChars(cwd, nullptr);
    int fd;
    pid_t pid = forkpty(&fd, nullptr, nullptr, nullptr);
    if (pid == 0) {
        chdir(w);
        execl("/system/bin/sh", "sh", "-c", c, nullptr);
        _exit(1);
    }
    env->ReleaseStringUTFChars(cmd, c);
    env->ReleaseStringUTFChars(cwd, w);
    fcntl(fd, F_SETFL, O_NONBLOCK);
    return fd;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_ubuntubox_app_TerminalSession_readPty(
    JNIEnv* env, jobject, jint fd, jbyteArray buf) {
    jbyte* b = env->GetByteArrayElements(buf, nullptr);
    int n = read(fd, b, env->GetArrayLength(buf));
    env->ReleaseByteArrayElements(buf, b, 0);
    return n;
}

extern "C" JNIEXPORT void JNICALL
Java_com_ubuntubox_app_TerminalSession_writePty(
    JNIEnv* env, jobject, jint fd, jstring s) {
    const char* str = env->GetStringUTFChars(s, nullptr);
    write(fd, str, strlen(str));
    env->ReleaseStringUTFChars(s, str);
}