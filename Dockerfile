FROM eclipse-temurin:21-jdk-noble@sha256:94b1944cddd1829ecf6adec6f7b0dd9eb8727320d91309cf053ee9429baf5630 AS build

ARG CMDLINE_TOOLS_VERSION=17093898
ARG CMDLINE_TOOLS_SHA1=004febf4fc1c08a429c3a8bb9811ce5b48c69652

ENV ANDROID_HOME=/opt/android-sdk
ENV GRADLE_USER_HOME=/gradle
ENV PATH=${PATH}:${ANDROID_HOME}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools

RUN apt-get update \
  && apt-get install -y --no-install-recommends curl unzip \
  && rm -rf /var/lib/apt/lists/*

# Construir la imagen implica aceptar las licencias del SDK de Android.
RUN curl -fsSL -o /tmp/tools.zip \
    "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip" \
  && echo "${CMDLINE_TOOLS_SHA1}  /tmp/tools.zip" | sha1sum -c - \
  && mkdir -p "${ANDROID_HOME}/cmdline-tools" \
  && unzip -q /tmp/tools.zip -d "${ANDROID_HOME}/cmdline-tools" \
  && mv "${ANDROID_HOME}/cmdline-tools/cmdline-tools" "${ANDROID_HOME}/cmdline-tools/latest" \
  && rm /tmp/tools.zip \
  && yes | sdkmanager --licenses > /dev/null \
  && sdkmanager --install "platform-tools" "platforms;android-36" "build-tools;36.0.0" > /dev/null

WORKDIR /app

FROM build AS emulator

ENV ANDROID_AVD_HOME=/avd
ENV PATH=${PATH}:${ANDROID_HOME}/emulator

RUN apt-get update \
  && apt-get install -y --no-install-recommends \
    libasound2t64 libdbus-1-3 libegl1 libfontconfig1 libgl1 libice6 libnss3 libpulse0 libsm6 libx11-6 libx11-xcb1 \
    libxcb-cursor0 libxcb-icccm4 libxcb-image0 libxcb-keysyms1 libxcb-randr0 libxcb-render-util0 \
    libxcb-shape0 libxcb-xinerama0 libxcb-xkb1 libxcomposite1 libxcursor1 libxdamage1 libxi6 \
    libxkbcommon-x11-0 libxkbfile1 libxrandr2 libxtst6 \
  && rm -rf /var/lib/apt/lists/*

RUN sdkmanager --install "emulator" "system-images;android-36;google_apis;x86_64" > /dev/null
