.PHONY: image emulator-image build assemble lint test clean apk sign emulator install

BUILD_IMAGE := adivinar-el-numero-build
EMULATOR_IMAGE := adivinar-el-numero-emulator
EMULATOR_CONTAINER := adivinar-el-numero-emulator
GRADLE_VOLUME := adivinar-el-numero-gradle
MAVEN_VOLUME := adivinar-el-numero-maven
AVD_VOLUME := adivinar-el-numero-avd
XAUTHORITY ?= $(HOME)/.Xauthority

GRADLE := docker run --rm -v "$(CURDIR):/app" -v $(GRADLE_VOLUME):/gradle -v $(MAVEN_VOLUME):/root/.m2 \
	-e ANDROID_USER_HOME=/gradle/android $(BUILD_IMAGE) ./gradlew --no-daemon

image:
	docker build --target build -t $(BUILD_IMAGE) .

emulator-image:
	docker build --target emulator -t $(EMULATOR_IMAGE) .

build: image
	$(GRADLE) build

assemble: image
	$(GRADLE) assemble

lint: image
	$(GRADLE) lint

test: image
	$(GRADLE) testDebugUnitTest

clean: image
	$(GRADLE) clean

apk: image
	$(GRADLE) assembleRelease

sign:
	@docker run --rm --network none -e APP_SIGNING_PASSWORD \
		-v "$(CURDIR):/app" -v "$(KEYSTORE_FILE):/keystore.jks:ro" \
		$(BUILD_IMAGE) bash tools/sign-apk.sh "$(APK)"

emulator: emulator-image
	docker run --rm --init --name $(EMULATOR_CONTAINER) \
		--device /dev/kvm --shm-size 1g \
		-e DISPLAY -e XAUTHORITY=/tmp/.Xauthority \
		-v /tmp/.X11-unix:/tmp/.X11-unix -v "$(XAUTHORITY):/tmp/.Xauthority:ro" \
		-v "$(CURDIR):/app:ro" -v $(AVD_VOLUME):/avd \
		$(EMULATOR_IMAGE) bash tools/emulator.sh

install: image
	$(GRADLE) assembleDebug
	docker exec $(EMULATOR_CONTAINER) adb wait-for-device
	docker exec $(EMULATOR_CONTAINER) adb install -r app/build/outputs/apk/debug/app-debug.apk
	docker exec $(EMULATOR_CONTAINER) adb shell am start -n derivadadx.juegodelnumero/.MainActivity
