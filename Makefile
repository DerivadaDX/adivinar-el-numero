.DEFAULT_GOAL := build

.PHONY: apk assemble build clean emulator emulator-image format format-check image install lint sign test

BUILD_IMAGE := adivinar-el-numero-build
EMULATOR_IMAGE := adivinar-el-numero-emulator
EMULATOR_CONTAINER := adivinar-el-numero-emulator
GRADLE_VOLUME ?= adivinar-el-numero-gradle
MAVEN_VOLUME ?= adivinar-el-numero-maven
AVD_VOLUME := adivinar-el-numero-avd
XAUTHORITY ?= $(HOME)/.Xauthority

GRADLE := docker run --rm -v "$(CURDIR):/app" -v $(GRADLE_VOLUME):/gradle -v $(MAVEN_VOLUME):/root/.m2 \
	-e ANDROID_USER_HOME=/gradle/android $(BUILD_IMAGE) ./gradlew --no-daemon

apk: image
	$(GRADLE) assembleRelease

assemble: image
	$(GRADLE) assemble

build: image
	$(GRADLE) build

clean: image
	$(GRADLE) clean

emulator: emulator-image
	docker run --rm --init --name $(EMULATOR_CONTAINER) \
		--device /dev/kvm --shm-size 1g \
		-e DISPLAY -e XAUTHORITY=/tmp/.Xauthority \
		-v /tmp/.X11-unix:/tmp/.X11-unix -v "$(XAUTHORITY):/tmp/.Xauthority:ro" \
		-v "$(CURDIR):/app:ro" -v $(AVD_VOLUME):/avd \
		$(EMULATOR_IMAGE) bash tools/emulator.sh

emulator-image:
	docker build --target emulator -t $(EMULATOR_IMAGE) .

format: image
	$(GRADLE) ktlintFormat

format-check: image
	$(GRADLE) ktlintCheck

image:
	docker build --target build -t $(BUILD_IMAGE) .

install: image
	$(GRADLE) assembleDebug
	docker exec $(EMULATOR_CONTAINER) adb wait-for-device shell \
		'until [ "$$(getprop sys.boot_completed)" = 1 ]; do sleep 1; done'
	docker exec $(EMULATOR_CONTAINER) adb install -r app/build/outputs/apk/debug/app-debug.apk
	docker exec $(EMULATOR_CONTAINER) adb shell am start -n derivadadx.juegodelnumero/.MainActivity

lint: image
	$(GRADLE) lint

sign:
	@docker run --rm --network none -e APP_SIGNING_PASSWORD \
		-v "$(CURDIR):/app" -v "$(KEYSTORE_FILE):/keystore.jks:ro" \
		$(BUILD_IMAGE) bash tools/sign-apk.sh "$(APK)"

test: image
	$(GRADLE) testDebugUnitTest
