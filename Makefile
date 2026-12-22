.PHONY: image emulator-image build clean emulator install

BUILD_IMAGE := adivinar-el-numero-build
EMULATOR_IMAGE := adivinar-el-numero-emulator
EMULATOR_CONTAINER := adivinar-el-numero-emulator
GRADLE_VOLUME := adivinar-el-numero-gradle
AVD_VOLUME := adivinar-el-numero-avd
XAUTHORITY ?= $(HOME)/.Xauthority

GRADLE := docker run --rm -v "$(CURDIR):/app" -v $(GRADLE_VOLUME):/gradle $(BUILD_IMAGE) ./gradlew --no-daemon

image:
	docker build --target build -t $(BUILD_IMAGE) .

emulator-image:
	docker build --target emulator -t $(EMULATOR_IMAGE) .

build: image
	$(GRADLE) build

clean: image
	$(GRADLE) clean

# Abre el emulador en una ventana. Requiere KVM y un escritorio con X11.
emulator: emulator-image
	docker run --rm --init --name $(EMULATOR_CONTAINER) \
		--device /dev/kvm --shm-size 1g \
		-e DISPLAY -e XAUTHORITY=/tmp/.Xauthority \
		-v /tmp/.X11-unix:/tmp/.X11-unix -v "$(XAUTHORITY):/tmp/.Xauthority:ro" \
		-v "$(CURDIR):/app:ro" -v $(AVD_VOLUME):/avd \
		$(EMULATOR_IMAGE) bash tools/emulator.sh

# Compila, instala y abre la app en el emulador iniciado con `make emulator`.
install: image
	$(GRADLE) assembleDebug
	docker exec $(EMULATOR_CONTAINER) adb wait-for-device
	docker exec $(EMULATOR_CONTAINER) adb install -r app/build/outputs/apk/debug/app-debug.apk
	docker exec $(EMULATOR_CONTAINER) adb shell am start -n derivadadx.juegodelnumero/.MainActivity
