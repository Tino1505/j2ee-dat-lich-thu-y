document.addEventListener("DOMContentLoaded", function () {
  const MIN_DATE = document.querySelector(".booking-shell").dataset.minDate;
  const MAX_DATE = document.querySelector(".booking-shell").dataset.maxDate;
  const HAS_PETS =
    document.querySelector(".booking-shell").dataset.hasPets === "true";
  const PHONE_VERIFIED =
    document.querySelector(".booking-shell").dataset.phoneVerified === "true";

  const bookingForm = document.getElementById("bookingSubmitForm");
  const hiddenServiceId = document.getElementById("hiddenServiceId");
  const hiddenDoctorId = document.getElementById("hiddenDoctorId");
  const hiddenBookingDate = document.getElementById("hiddenBookingDate");
  const hiddenPetId = document.getElementById("hiddenPetId");
  const hiddenExtraPetNames = document.getElementById("hiddenExtraPetNames");
  const hiddenStartTime = document.getElementById("hiddenStartTime");

  const tabBtnService = document.getElementById("tabBtnService");
  const tabBtnMedical = document.getElementById("tabBtnMedical");
  const tabPanelService = document.getElementById("tabPanelService");
  const tabPanelMedical = document.getElementById("tabPanelMedical");

  const groomingServiceSelect = document.getElementById(
    "groomingServiceSelect",
  );
  const groomingAreaSelect = document.getElementById("groomingAreaSelect");
  const servicePreviewCard = document.getElementById("servicePreviewCard");

  const specialtySelect = document.getElementById("specialtySelect");
  const doctorSelect = document.getElementById("doctorSelect");
  const vetServiceSelect = document.getElementById("vetServiceSelect");
  const bookingDateInput = document.getElementById("bookingDateInput");
  const medicalPreviewCard = document.getElementById("medicalPreviewCard");

  const quickDateButtons = document.querySelectorAll(".js-quick-date");
  const slotDateWrap = document.getElementById("slotDateWrap");
  const slotDateLabel = document.getElementById("slotDateLabel");
  const slotLoadingSpinner = document.getElementById("slotLoadingSpinner");
  const slotSkeletonGrid = document.getElementById("slotSkeletonGrid");
  const availableSlotBadge = document.getElementById("availableSlotBadge");
  const availableSlotCountText = document.getElementById(
    "availableSlotCountText",
  );
  const promptSelectDateBox = document.getElementById("promptSelectDateBox");
  const promptSelectDateText = document.getElementById("promptSelectDateText");
  const slotLegendBar = document.getElementById("slotLegendBar");
  const timeSlotGrid = document.getElementById("timeSlotGrid");
  const emptySlotsAlert = document.getElementById("emptySlotsAlert");
  const fullSlotsAlert = document.getElementById("fullSlotsAlert");
  const slotErrorAlert = document.getElementById("slotErrorAlert");
  const clientValidationAlert = document.getElementById(
    "clientValidationAlert",
  );

  const petCards = document.querySelectorAll(".js-pet-card");
  const customerNoteInput = document.getElementById("customerNoteInput");
  const noteCharCount = document.getElementById("noteCharCount");

  const confirmBookingBtn = document.getElementById("confirmBookingBtn");
  const confirmBtnSpinner = document.getElementById("confirmBtnSpinner");
  const confirmBtnIcon = document.getElementById("confirmBtnIcon");
  const confirmBtnText = document.getElementById("confirmBtnText");

  const summaryTypeDisplay = document.getElementById("summaryTypeDisplay");
  const summaryServiceOrSpecLabel = document.getElementById(
    "summaryServiceOrSpecLabel",
  );
  const summaryServiceDisplay = document.getElementById(
    "summaryServiceDisplay",
  );
  const summarySpecialtyRow = document.getElementById("summarySpecialtyRow");
  const summarySpecialtyDisplay = document.getElementById(
    "summarySpecialtyDisplay",
  );
  const summaryProviderLabel = document.getElementById("summaryProviderLabel");
  const summaryProviderDisplay = document.getElementById(
    "summaryProviderDisplay",
  );
  const summaryDateDisplay = document.getElementById("summaryDateDisplay");
  const summaryTimeDisplay = document.getElementById("summaryTimeDisplay");
  const summaryPetDisplay = document.getElementById("summaryPetDisplay");
  const summaryTotalPrice = document.getElementById("summaryTotalPrice");

  const ALL_DOCTORS = doctorSelect
    ? Array.from(doctorSelect.options)
        .filter((opt) => opt.value !== "")
        .map((opt) => ({
          id: opt.value,
          name: opt.dataset.name || opt.textContent.trim(),
          specialty: (opt.dataset.specialty || "").trim(),
        }))
    : [];

  let activeTab =
    tabBtnMedical && tabBtnMedical.classList.contains("active")
      ? "MEDICAL"
      : "SERVICE";
  let isSubmitting = false;

  function formatVnd(amount) {
    return Number(amount || 0).toLocaleString("vi-VN") + "đ";
  }

  function formatDateVn(iso) {
    if (!iso || !iso.includes("-")) return "";
    const p = iso.split("-");
    return `${p[2]}/${p[1]}/${p[0]}`;
  }

  function formatIsoDate(d) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function resolveServiceImage(code, imageUrl, isMedical) {
    if (imageUrl && imageUrl.trim() !== "") return imageUrl;
    const map = {
      VET_GENERAL: "/images/services/vet-general.jpg",
      VET_VACCINE: "/images/services/vet-vaccine.jpg",
      VET_DERMA: "/images/services/vet-derma.svg",
      GRM_BATH: "/images/services/grm-bath.jpg",
      GRM_FULL_SPA: "/images/services/grm-full-spa.svg",
      GRM_SHAVE: "/images/services/grm-shave.svg",
    };
    if (map[code]) return map[code];
    return isMedical
      ? "/images/services/cat-vet-exam.jpg"
      : "/images/services/cat-spa-grooming.jpg";
  }

  function getCurrentDate() {
    return bookingDateInput && bookingDateInput.value
      ? bookingDateInput.value
      : "";
  }

  function setBothDates(isoDate) {
    if (bookingDateInput) bookingDateInput.value = isoDate || "";
    if (hiddenBookingDate) hiddenBookingDate.value = isoDate || "";
    const formatted = formatDateVn(isoDate);
    if (slotDateWrap) slotDateWrap.classList.toggle("d-none", !formatted);
    if (slotDateLabel) slotDateLabel.textContent = formatted;
    if (summaryDateDisplay)
      summaryDateDisplay.textContent = formatted || "Chưa chọn";
    updateQuickDateHighlight(isoDate);
  }

  function updateQuickDateHighlight(isoDate) {
    const today = new Date();
    const todayIso = formatIsoDate(today);
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);
    const tomorrowIso = formatIsoDate(tomorrow);

    quickDateButtons.forEach((btn) => {
      const offset = btn.dataset.offset;
      const isActive =
        Boolean(isoDate) &&
        ((offset === "0" && isoDate === todayIso) ||
          (offset === "1" && isoDate === tomorrowIso));
      btn.classList.toggle("active", isActive);
    });
  }

  function updateGroomingPreviewAndArea() {
    if (!groomingServiceSelect) return;
    const opt =
      groomingServiceSelect.options[groomingServiceSelect.selectedIndex];
    const hasValue = Boolean(opt && opt.value);

    if (servicePreviewCard)
      servicePreviewCard.classList.toggle("d-none", !hasValue);

    if (!hasValue) {
      if (groomingAreaSelect) {
        groomingAreaSelect.innerHTML =
          '<option value="">-- Chọn dịch vụ trước --</option>';
        groomingAreaSelect.disabled = true;
      }
      return;
    }

    const name = opt.dataset.name || opt.textContent.trim();
    const price = opt.dataset.price || 0;
    const duration = opt.dataset.duration || 60;
    const code = opt.dataset.code || "";
    const imageUrl = opt.dataset.image || "";
    const resId = opt.dataset.resourceId || "";
    const resCode = opt.dataset.resourceCode || "";
    const resName = opt.dataset.resourceName || "Khu Spa";
    const resCap = opt.dataset.resourceCapacity || "";
    const shortAreaLabel =
      resCode === "GROOMING_AREA"
        ? resCap
          ? `Khu Spa (${resCap} chỗ)`
          : "Khu Spa"
        : resCap
          ? `${resName} (${resCap} chỗ)`
          : resName;

    const imgEl = document.getElementById("servicePreviewImg");
    const nameEl = document.getElementById("servicePreviewName");
    const durEl = document.getElementById("servicePreviewDuration");
    const priceEl = document.getElementById("servicePreviewPrice");

    if (imgEl) imgEl.src = resolveServiceImage(code, imageUrl, false);
    if (nameEl) nameEl.textContent = name;
    if (durEl) durEl.textContent = `${duration} phút`;
    if (priceEl) priceEl.textContent = formatVnd(price);

    if (groomingAreaSelect) {
      groomingAreaSelect.innerHTML = "";
      const areaOpt = document.createElement("option");
      areaOpt.value = resId;
      areaOpt.textContent = shortAreaLabel;
      areaOpt.title = resName;
      areaOpt.selected = true;
      groomingAreaSelect.appendChild(areaOpt);
      groomingAreaSelect.disabled = groomingAreaSelect.options.length <= 1;
    }
  }

  function updateMedicalPreview() {
    if (!vetServiceSelect) return;
    const opt = vetServiceSelect.options[vetServiceSelect.selectedIndex];
    const hasValue = Boolean(opt && opt.value);

    if (medicalPreviewCard)
      medicalPreviewCard.classList.toggle("d-none", !hasValue);
    if (!hasValue) return;

    const name = opt.dataset.name || opt.textContent.trim();
    const price = opt.dataset.price || 0;
    const duration = opt.dataset.duration || 30;
    const code = opt.dataset.code || "";
    const imageUrl = opt.dataset.image || "";

    const imgEl = document.getElementById("medicalPreviewImg");
    const nameEl = document.getElementById("medicalPreviewName");
    const durEl = document.getElementById("medicalPreviewDuration");
    const priceEl = document.getElementById("medicalPreviewPrice");

    if (imgEl) imgEl.src = resolveServiceImage(code, imageUrl, true);
    if (nameEl) nameEl.textContent = name;
    if (durEl) durEl.textContent = `${duration} phút`;
    if (priceEl) priceEl.textContent = formatVnd(price);
  }

  function populateDoctorOptions(specialtyFilter, preserveDoctorId) {
    if (!doctorSelect) return;
    const list = specialtyFilter
      ? ALL_DOCTORS.filter((d) => d.specialty === specialtyFilter)
      : ALL_DOCTORS;

    doctorSelect.innerHTML = "";
    const placeholder = document.createElement("option");
    placeholder.value = "";
    placeholder.textContent = "-- Chọn bác sĩ --";
    doctorSelect.appendChild(placeholder);

    list.forEach((doc) => {
      const opt = document.createElement("option");
      opt.value = doc.id;
      opt.textContent = doc.name;
      opt.dataset.name = doc.name;
      opt.dataset.specialty = doc.specialty;
      if (preserveDoctorId && String(doc.id) === String(preserveDoctorId)) {
        opt.selected = true;
      }
      doctorSelect.appendChild(opt);
    });
    doctorSelect.disabled = list.length === 0;
  }

  function syncHiddenFieldsAndSummary() {
    const isMedical = activeTab === "MEDICAL";
    const selectedServiceOpt = isMedical
      ? vetServiceSelect
        ? vetServiceSelect.options[vetServiceSelect.selectedIndex]
        : null
      : groomingServiceSelect
        ? groomingServiceSelect.options[groomingServiceSelect.selectedIndex]
        : null;

    const serviceId =
      selectedServiceOpt && selectedServiceOpt.value
        ? selectedServiceOpt.value
        : "";
    const doctorId =
      isMedical && doctorSelect && doctorSelect.value ? doctorSelect.value : "";
    const dateVal = getCurrentDate();

    if (hiddenServiceId) hiddenServiceId.value = serviceId;
    if (hiddenDoctorId) hiddenDoctorId.value = doctorId;
    if (hiddenBookingDate) hiddenBookingDate.value = dateVal;

    if (summaryTypeDisplay)
      summaryTypeDisplay.textContent = isMedical ? "Khám bệnh" : "Dịch vụ";
    if (summaryServiceOrSpecLabel)
      summaryServiceOrSpecLabel.textContent = isMedical
        ? "Dịch vụ khám"
        : "Dịch vụ";
    if (summaryProviderLabel)
      summaryProviderLabel.textContent = isMedical
        ? "Bác sĩ khám"
        : "Khu vực phục vụ";
    if (summarySpecialtyRow)
      summarySpecialtyRow.classList.toggle("d-none", !isMedical);

    if (serviceId && selectedServiceOpt) {
      if (summaryServiceDisplay)
        summaryServiceDisplay.textContent =
          selectedServiceOpt.dataset.name ||
          selectedServiceOpt.textContent.trim();
      if (summaryTotalPrice)
        summaryTotalPrice.textContent = formatVnd(
          selectedServiceOpt.dataset.price || 0,
        );
    } else {
      if (summaryServiceDisplay)
        summaryServiceDisplay.textContent = "Chưa chọn";
      if (summaryTotalPrice) summaryTotalPrice.textContent = "0đ";
    }

    if (isMedical) {
      const specVal = specialtySelect ? specialtySelect.value : "";
      if (summarySpecialtyDisplay)
        summarySpecialtyDisplay.textContent = specVal || "Chưa chọn";
      const docOpt = doctorSelect
        ? doctorSelect.options[doctorSelect.selectedIndex]
        : null;
      if (summaryProviderDisplay) {
        summaryProviderDisplay.textContent =
          docOpt && docOpt.value
            ? docOpt.dataset.name || docOpt.textContent.trim()
            : "Chưa chọn";
      }
    } else {
      if (summaryProviderDisplay) {
        if (serviceId && selectedServiceOpt) {
          const resCode = selectedServiceOpt.dataset.resourceCode || "";
          const resCap = selectedServiceOpt.dataset.resourceCapacity || "";
          summaryProviderDisplay.textContent =
            resCode === "GROOMING_AREA"
              ? resCap
                ? `Khu Spa (${resCap} chỗ)`
                : "Khu Spa"
              : selectedServiceOpt.dataset.resourceName || "Khu Spa";
        } else {
          summaryProviderDisplay.textContent = "Chưa chọn";
        }
      }
    }

    if (summaryDateDisplay)
      summaryDateDisplay.textContent = formatDateVn(dateVal) || "Chưa chọn";
    updateSubmitButtonState();
  }

  function updateSubmitButtonState() {
    if (!confirmBookingBtn) return;
    confirmBookingBtn.disabled = isSubmitting;
  }

  function selectSlot(timeVal, rangeText) {
    if (hiddenStartTime) hiddenStartTime.value = timeVal || "";
    document.querySelectorAll(".js-slot-btn").forEach((btn) => {
      btn.classList.toggle(
        "slot-selected",
        Boolean(timeVal) && btn.dataset.time === timeVal,
      );
    });
    if (summaryTimeDisplay) {
      summaryTimeDisplay.textContent = timeVal
        ? rangeText || timeVal
        : "Chưa chọn";
    }
    if (clientValidationAlert) clientValidationAlert.classList.add("d-none");
    updateSubmitButtonState();
  }

  function bindSlotButtons() {
    document.querySelectorAll(".js-slot-btn").forEach((btn) => {
      btn.addEventListener("click", function () {
        if (btn.disabled) return;
        selectSlot(btn.dataset.time, btn.dataset.range);
      });
    });
  }

  function showPromptState(message) {
    if (promptSelectDateBox) promptSelectDateBox.classList.remove("d-none");
    if (promptSelectDateText) promptSelectDateText.textContent = message;
    if (slotLegendBar) slotLegendBar.classList.add("d-none");
    if (timeSlotGrid) {
      timeSlotGrid.innerHTML = "";
      timeSlotGrid.classList.add("d-none");
    }
    if (emptySlotsAlert) emptySlotsAlert.classList.add("d-none");
    if (fullSlotsAlert) fullSlotsAlert.classList.add("d-none");
    if (slotErrorAlert) slotErrorAlert.classList.add("d-none");
    if (availableSlotCountText) availableSlotCountText.textContent = "0";
    if (availableSlotBadge) {
      availableSlotBadge.classList.remove("badge-vet");
      availableSlotBadge.classList.add("bg-secondary-subtle", "text-muted");
    }
    selectSlot("", "");
  }

  function setLoadingState(loading) {
    if (slotLoadingSpinner)
      slotLoadingSpinner.classList.toggle("d-none", !loading);
    if (slotSkeletonGrid) slotSkeletonGrid.classList.toggle("d-none", !loading);
    if (timeSlotGrid && loading) timeSlotGrid.classList.add("d-none");
    if (loading) {
      if (promptSelectDateBox) promptSelectDateBox.classList.add("d-none");
      if (emptySlotsAlert) emptySlotsAlert.classList.add("d-none");
      if (fullSlotsAlert) fullSlotsAlert.classList.add("d-none");
      if (slotErrorAlert) slotErrorAlert.classList.add("d-none");
    }
  }

  function renderSlots(slots, availableCount) {
    const visibleSlots = (slots || []).filter(
      (slot) => slot.available || slot.state === "BOOKED",
    );

    if (promptSelectDateBox) promptSelectDateBox.classList.add("d-none");
    if (slotLegendBar)
      slotLegendBar.classList.toggle("d-none", visibleSlots.length === 0);

    if (availableSlotCountText)
      availableSlotCountText.textContent = availableCount;
    if (availableSlotBadge) {
      availableSlotBadge.classList.remove(
        "badge-vet",
        "bg-secondary-subtle",
        "text-muted",
      );
      if (availableCount > 0) {
        availableSlotBadge.classList.add("badge-vet");
      } else {
        availableSlotBadge.classList.add("bg-secondary-subtle", "text-muted");
      }
    }

    if (emptySlotsAlert)
      emptySlotsAlert.classList.toggle("d-none", visibleSlots.length > 0);
    if (fullSlotsAlert)
      fullSlotsAlert.classList.toggle(
        "d-none",
        !(visibleSlots.length > 0 && availableCount === 0),
      );

    if (!timeSlotGrid) return;
    timeSlotGrid.innerHTML = "";
    timeSlotGrid.classList.toggle("d-none", visibleSlots.length === 0);

    selectSlot("", "");

    visibleSlots.forEach((slot) => {
      const btn = document.createElement("button");
      btn.type = "button";
      const range = `${slot.startTime} – ${slot.endTime}`;
      const stateClass = slot.available ? "slot-available" : "slot-booked";

      btn.className = `booking-slot-btn js-slot-btn ${stateClass}`;
      btn.disabled = !slot.available;
      btn.title = slot.reason || "";
      btn.dataset.time = slot.startTime;
      btn.dataset.range = range;
      btn.textContent = slot.startTime;
      timeSlotGrid.appendChild(btn);
    });

    bindSlotButtons();
  }

  let slotRequestId = 0;
  let slotAbortController;
  async function fetchAvailableSlots() {
    const requestId = ++slotRequestId;
    slotAbortController?.abort();
    slotAbortController = new AbortController();
    syncHiddenFieldsAndSummary();
    const serviceId = hiddenServiceId ? hiddenServiceId.value : "";
    const doctorId = hiddenDoctorId ? hiddenDoctorId.value : "";
    const dateVal = getCurrentDate();

    if (!dateVal) {
      showPromptState(
        "Vui lòng chọn ngày hẹn để hiển thị các khung giờ trống.",
      );
      return;
    }
    if (activeTab === "MEDICAL" && !doctorId) {
      showPromptState(
        "Vui lòng chọn bác sĩ khám để hiển thị khung giờ trống trong ngày.",
      );
      return;
    }
    if (!serviceId) {
      showPromptState(
        activeTab === "MEDICAL"
          ? "Vui lòng chọn dịch vụ khám bệnh để hiển thị khung giờ trống."
          : "Vui lòng chọn tên dịch vụ để hiển thị khung giờ trống.",
      );
      return;
    }

    const params = new URLSearchParams({ serviceId, date: dateVal });
    if (activeTab === "MEDICAL" && doctorId) {
      params.set("doctorId", doctorId);
    }

    setLoadingState(true);
    try {
      const res = await fetch(
        `/api/v1/availability/slots?${params.toString()}`,
        {
          signal: slotAbortController.signal,
          headers: { Accept: "application/json" },
        },
      );
      if (!res.ok) {
        const err = await res.json().catch(() => ({}));
        throw new Error(
          err.message || "Không thể tải danh sách khung giờ trống.",
        );
      }
      const data = await res.json();
      if (requestId !== slotRequestId) return;
      setLoadingState(false);
      renderSlots(data.slots || [], data.availableCount || 0);
    } catch (err) {
      if (err.name === "AbortError" || requestId !== slotRequestId) return;
      setLoadingState(false);
      if (slotErrorAlert) {
        slotErrorAlert.textContent =
          err.message || "Lỗi kết nối khi tải khung giờ.";
        slotErrorAlert.classList.remove("d-none");
      }
      renderSlots([], 0);
    }
  }

  function switchTab(targetTab) {
    activeTab = targetTab;
    const isMedical = targetTab === "MEDICAL";

    if (tabBtnService) {
      tabBtnService.classList.toggle("active", !isMedical);
      tabBtnService.setAttribute("aria-selected", String(!isMedical));
    }
    if (tabBtnMedical) {
      tabBtnMedical.classList.toggle("active", isMedical);
      tabBtnMedical.setAttribute("aria-selected", String(isMedical));
    }
    if (tabPanelService) tabPanelService.classList.toggle("d-none", isMedical);
    if (tabPanelMedical) tabPanelMedical.classList.toggle("d-none", !isMedical);

    if (isMedical) {
      updateMedicalPreview();
    } else {
      updateGroomingPreviewAndArea();
    }

    fetchAvailableSlots();
  }

  if (tabBtnService)
    tabBtnService.addEventListener("click", () => switchTab("SERVICE"));
  if (tabBtnMedical)
    tabBtnMedical.addEventListener("click", () => switchTab("MEDICAL"));

  if (groomingServiceSelect) {
    groomingServiceSelect.addEventListener("change", () => {
      updateGroomingPreviewAndArea();
      fetchAvailableSlots();
    });
  }

  if (specialtySelect) {
    specialtySelect.addEventListener("change", () => {
      const currentDocId = doctorSelect ? doctorSelect.value : "";
      populateDoctorOptions(specialtySelect.value.trim(), currentDocId);
      fetchAvailableSlots();
    });
  }
  if (doctorSelect) {
    doctorSelect.addEventListener("change", () => {
      const opt = doctorSelect.options[doctorSelect.selectedIndex];
      if (opt && opt.value && opt.dataset.specialty && specialtySelect) {
        specialtySelect.value = opt.dataset.specialty;
        populateDoctorOptions(opt.dataset.specialty, opt.value);
      }
      fetchAvailableSlots();
    });
  }
  if (vetServiceSelect) {
    vetServiceSelect.addEventListener("change", () => {
      updateMedicalPreview();
      fetchAvailableSlots();
    });
  }

  document.querySelectorAll(".js-booking-date-input").forEach((input) => {
    input.addEventListener("change", () => {
      setBothDates(input.value);
      fetchAvailableSlots();
    });
  });

  quickDateButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
      const offset = btn.dataset.offset;
      let targetDate;
      if (offset === "next") {
        const base = getCurrentDate()
          ? new Date(getCurrentDate() + "T00:00:00")
          : new Date();
        base.setDate(base.getDate() + 1);
        targetDate = base;
      } else {
        targetDate = new Date();
        targetDate.setDate(targetDate.getDate() + parseInt(offset, 10));
      }
      let iso = formatIsoDate(targetDate);
      if (MIN_DATE && iso < MIN_DATE) iso = MIN_DATE;
      if (MAX_DATE && iso > MAX_DATE) iso = MAX_DATE;
      setBothDates(iso);
      fetchAvailableSlots();
    });
  });

  function syncSelectedPets() {
    const activeCards = Array.from(petCards).filter((c) =>
      c.classList.contains("active"),
    );
    if (activeCards.length === 0) {
      if (hiddenPetId) hiddenPetId.value = "";
      if (hiddenExtraPetNames) hiddenExtraPetNames.value = "";
      if (summaryPetDisplay) summaryPetDisplay.textContent = "Chưa chọn";
    } else {
      if (hiddenPetId) hiddenPetId.value = activeCards[0].dataset.petId || "";
      const extraNames = activeCards
        .slice(1)
        .map((c) => c.dataset.petName || "")
        .filter(Boolean);
      if (hiddenExtraPetNames)
        hiddenExtraPetNames.value = extraNames.join(", ");
      const allNames = activeCards
        .map((c) => c.dataset.petName || "")
        .filter(Boolean);
      if (summaryPetDisplay)
        summaryPetDisplay.textContent = allNames.join(", ");
    }
    updateSubmitButtonState();
  }

  petCards.forEach((card) => {
    const toggleThisPet = () => {
      card.classList.toggle("active");
      syncSelectedPets();
    };
    card.addEventListener("click", toggleThisPet);
    card.addEventListener("keydown", (e) => {
      if (e.key === "Enter" || e.key === " ") {
        e.preventDefault();
        toggleThisPet();
      }
    });
  });

  if (customerNoteInput && noteCharCount) {
    const updateCount = () => {
      noteCharCount.textContent = String(customerNoteInput.value.length);
    };
    customerNoteInput.addEventListener("input", updateCount);
    updateCount();
  }

  if (bookingForm) {
    bookingForm.addEventListener("submit", (e) => {
      if (isSubmitting) {
        e.preventDefault();
        return;
      }

      [
        groomingServiceSelect,
        specialtySelect,
        doctorSelect,
        vetServiceSelect,
        bookingDateInput,
      ].forEach((el) => {
        if (el) el.classList.remove("is-invalid");
      });

      const errors = [];
      if (!PHONE_VERIFIED) {
        errors.push(
          "Vui lòng xác thực số điện thoại bằng mã OTP trước khi đặt lịch.",
        );
      }
      if (activeTab === "MEDICAL") {
        if (!specialtySelect || !specialtySelect.value) {
          errors.push("Vui lòng chọn chuyên khoa khám.");
          if (specialtySelect) specialtySelect.classList.add("is-invalid");
        }
        if (!hiddenDoctorId || !hiddenDoctorId.value) {
          errors.push("Vui lòng chọn bác sĩ khám phụ trách.");
          if (doctorSelect) doctorSelect.classList.add("is-invalid");
        }
        if (!hiddenServiceId || !hiddenServiceId.value) {
          errors.push("Vui lòng chọn dịch vụ khám bệnh.");
          if (vetServiceSelect) vetServiceSelect.classList.add("is-invalid");
        }
      } else {
        if (!hiddenServiceId || !hiddenServiceId.value) {
          errors.push("Vui lòng chọn tên dịch vụ.");
          if (groomingServiceSelect)
            groomingServiceSelect.classList.add("is-invalid");
        }
      }
      if (!hiddenBookingDate || !hiddenBookingDate.value) {
        errors.push("Vui lòng chọn ngày hẹn.");
        if (bookingDateInput) bookingDateInput.classList.add("is-invalid");
      }
      if (!hiddenStartTime || !hiddenStartTime.value) {
        errors.push("Vui lòng chọn khung giờ còn trống.");
      }
      if (!hiddenPetId || !hiddenPetId.value) {
        errors.push("Vui lòng chọn thú cưng của bạn.");
      }

      if (errors.length > 0) {
        e.preventDefault();
        if (clientValidationAlert) {
          const items = errors.map((msg) => `<li>${msg}</li>`).join("");
          clientValidationAlert.innerHTML = `
                                <div class="fw-bold mb-1">
                                    <i class="bi bi-exclamation-octagon-fill me-1"></i>Vui lòng điền đầy đủ các thông tin bắt buộc:
                                </div>
                                <ul class="mb-0 ps-3">${items}</ul>
                            `;
          clientValidationAlert.classList.remove("d-none");
          clientValidationAlert.scrollIntoView({
            behavior: "smooth",
            block: "center",
          });
        }
        return;
      }

      if (clientValidationAlert) clientValidationAlert.classList.add("d-none");
      isSubmitting = true;
      if (confirmBookingBtn) confirmBookingBtn.disabled = true;
      if (confirmBtnSpinner) confirmBtnSpinner.classList.remove("d-none");
      if (confirmBtnIcon) confirmBtnIcon.classList.add("d-none");
      if (confirmBtnText) confirmBtnText.textContent = "ĐANG XỬ LÝ...";
    });
  }

  updateGroomingPreviewAndArea();
  updateMedicalPreview();
  populateDoctorOptions(
    specialtySelect ? specialtySelect.value.trim() : "",
    hiddenDoctorId ? hiddenDoctorId.value : "",
  );
  bindSlotButtons();
  updateQuickDateHighlight(getCurrentDate());

  const activeSlotBtn = document.querySelector(".js-slot-btn.slot-selected");
  if (activeSlotBtn && summaryTimeDisplay) {
    summaryTimeDisplay.textContent =
      activeSlotBtn.dataset.range || activeSlotBtn.dataset.time;
  }
  syncHiddenFieldsAndSummary();
});
