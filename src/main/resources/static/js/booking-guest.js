document.addEventListener("DOMContentLoaded", function () {
  const MIN_DATE = document.querySelector(".booking-shell").dataset.minDate;
  const MAX_DATE = document.querySelector(".booking-shell").dataset.maxDate;

  const form = document.getElementById("guestBookingForm");
  const hiddenServiceId = document.getElementById("hiddenServiceId");
  const hiddenDoctorId = document.getElementById("hiddenDoctorId");
  const hiddenBookingDate = document.getElementById("hiddenBookingDate");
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

  const guestFullName = document.getElementById("guestFullName");
  const guestPhone = document.getElementById("guestPhone");
  const guestEmail = document.getElementById("guestEmail");
  const petName = document.getElementById("petName");
  const petSpecies = document.getElementById("petSpecies");
  const extraPetNames = document.getElementById("extraPetNames");
  const customerNoteInput = document.getElementById("customerNoteInput");
  const noteCharCount = document.getElementById("noteCharCount");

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
  const summaryOwnerDisplay = document.getElementById("summaryOwnerDisplay");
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
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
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
    return (
      map[code] ||
      (isMedical
        ? "/images/services/cat-vet-exam.jpg"
        : "/images/services/cat-spa-grooming.jpg")
    );
  }

  function getCurrentDate() {
    return bookingDateInput && bookingDateInput.value
      ? bookingDateInput.value
      : "";
  }

  function setDateValue(isoDate) {
    if (bookingDateInput) bookingDateInput.value = isoDate || "";
    if (hiddenBookingDate) hiddenBookingDate.value = isoDate || "";
    const formatted = formatDateVn(isoDate);
    if (slotDateWrap) slotDateWrap.classList.toggle("d-none", !formatted);
    if (slotDateLabel) slotDateLabel.textContent = formatted;
    if (summaryDateDisplay)
      summaryDateDisplay.textContent = formatted || "Chưa chọn";

    const todayIso = formatIsoDate(new Date());
    const tm = new Date();
    tm.setDate(tm.getDate() + 1);
    const tomorrowIso = formatIsoDate(tm);
    quickDateButtons.forEach((btn) => {
      const offset = btn.dataset.offset;
      btn.classList.toggle(
        "active",
        Boolean(isoDate) &&
          ((offset === "0" && isoDate === todayIso) ||
            (offset === "1" && isoDate === tomorrowIso)),
      );
    });
  }

  function updateGroomingPreview() {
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
    const resCode = opt.dataset.resourceCode || "";
    const resName = opt.dataset.resourceName || "Khu Spa";
    const resCap = opt.dataset.resourceCapacity || "";
    const shortArea =
      resCode === "GROOMING_AREA"
        ? resCap
          ? `Khu Spa (${resCap} chỗ)`
          : "Khu Spa"
        : resName;

    document.getElementById("servicePreviewImg").src = resolveServiceImage(
      opt.dataset.code,
      opt.dataset.image,
      false,
    );
    document.getElementById("servicePreviewName").textContent =
      opt.dataset.name || opt.textContent.trim();
    document.getElementById("servicePreviewDuration").textContent =
      `${opt.dataset.duration || 60} phút`;
    document.getElementById("servicePreviewPrice").textContent = formatVnd(
      opt.dataset.price || 0,
    );

    if (groomingAreaSelect) {
      groomingAreaSelect.innerHTML = "";
      const areaOpt = document.createElement("option");
      areaOpt.value = opt.dataset.resourceId || "";
      areaOpt.textContent = shortArea;
      areaOpt.title = resName;
      areaOpt.selected = true;
      groomingAreaSelect.appendChild(areaOpt);
      groomingAreaSelect.disabled = true;
    }
  }

  function updateMedicalPreview() {
    if (!vetServiceSelect) return;
    const opt = vetServiceSelect.options[vetServiceSelect.selectedIndex];
    const hasValue = Boolean(opt && opt.value);
    if (medicalPreviewCard)
      medicalPreviewCard.classList.toggle("d-none", !hasValue);
    if (!hasValue) return;

    document.getElementById("medicalPreviewImg").src = resolveServiceImage(
      opt.dataset.code,
      opt.dataset.image,
      true,
    );
    document.getElementById("medicalPreviewName").textContent =
      opt.dataset.name || opt.textContent.trim();
    document.getElementById("medicalPreviewDuration").textContent =
      `${opt.dataset.duration || 30} phút`;
    document.getElementById("medicalPreviewPrice").textContent = formatVnd(
      opt.dataset.price || 0,
    );
  }

  function populateDoctorOptions(specialtyFilter, preserveDoctorId) {
    if (!doctorSelect) return;
    const list = specialtyFilter
      ? ALL_DOCTORS.filter((d) => d.specialty === specialtyFilter)
      : ALL_DOCTORS;
    doctorSelect.innerHTML = '<option value="">-- Chọn bác sĩ --</option>';
    list.forEach((doc) => {
      const opt = document.createElement("option");
      opt.value = doc.id;
      opt.textContent = doc.name;
      opt.dataset.name = doc.name;
      opt.dataset.specialty = doc.specialty;
      if (preserveDoctorId && String(doc.id) === String(preserveDoctorId))
        opt.selected = true;
      doctorSelect.appendChild(opt);
    });
  }

  function syncGuestSummary() {
    const ownerText =
      guestFullName && guestFullName.value.trim()
        ? guestFullName.value.trim()
        : "Chưa nhập";
    if (summaryOwnerDisplay) summaryOwnerDisplay.textContent = ownerText;

    const mainPet = petName && petName.value.trim() ? petName.value.trim() : "";
    const speciesText =
      petSpecies && petSpecies.value
        ? petSpecies.options[petSpecies.selectedIndex].textContent.trim()
        : "";
    const extra =
      extraPetNames && extraPetNames.value.trim()
        ? extraPetNames.value.trim()
        : "";
    let petSummary = mainPet
      ? speciesText
        ? `${mainPet} (${speciesText})`
        : mainPet
      : "";
    if (extra) petSummary = petSummary ? `${petSummary}, ${extra}` : extra;
    if (summaryPetDisplay)
      summaryPetDisplay.textContent = petSummary || "Chưa nhập";
  }

  function syncSummary() {
    const isMedical = activeTab === "MEDICAL";
    const svcOpt = isMedical
      ? vetServiceSelect
        ? vetServiceSelect.options[vetServiceSelect.selectedIndex]
        : null
      : groomingServiceSelect
        ? groomingServiceSelect.options[groomingServiceSelect.selectedIndex]
        : null;
    const serviceId = svcOpt && svcOpt.value ? svcOpt.value : "";
    const doctorId =
      isMedical && doctorSelect && doctorSelect.value ? doctorSelect.value : "";

    if (hiddenServiceId) hiddenServiceId.value = serviceId;
    if (hiddenDoctorId) hiddenDoctorId.value = doctorId;
    if (hiddenBookingDate) hiddenBookingDate.value = getCurrentDate();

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

    if (serviceId && svcOpt) {
      if (summaryServiceDisplay)
        summaryServiceDisplay.textContent =
          svcOpt.dataset.name || svcOpt.textContent.trim();
      if (summaryTotalPrice)
        summaryTotalPrice.textContent = formatVnd(svcOpt.dataset.price || 0);
    } else {
      if (summaryServiceDisplay)
        summaryServiceDisplay.textContent = "Chưa chọn";
      if (summaryTotalPrice) summaryTotalPrice.textContent = "0đ";
    }

    if (isMedical) {
      if (summarySpecialtyDisplay)
        summarySpecialtyDisplay.textContent =
          (specialtySelect && specialtySelect.value) || "Chưa chọn";
      const docOpt = doctorSelect
        ? doctorSelect.options[doctorSelect.selectedIndex]
        : null;
      if (summaryProviderDisplay)
        summaryProviderDisplay.textContent =
          docOpt && docOpt.value
            ? docOpt.dataset.name || docOpt.textContent.trim()
            : "Chưa chọn";
    } else {
      if (summaryProviderDisplay) {
        if (serviceId && svcOpt) {
          const resCode = svcOpt.dataset.resourceCode || "";
          const resCap = svcOpt.dataset.resourceCapacity || "";
          summaryProviderDisplay.textContent =
            resCode === "GROOMING_AREA"
              ? resCap
                ? `Khu Spa (${resCap} chỗ)`
                : "Khu Spa"
              : svcOpt.dataset.resourceName || "Khu Spa";
        } else {
          summaryProviderDisplay.textContent = "Chưa chọn";
        }
      }
    }
    syncGuestSummary();
  }

  function selectSlot(timeVal, rangeText) {
    if (hiddenStartTime) hiddenStartTime.value = timeVal || "";
    document.querySelectorAll(".js-slot-btn").forEach((btn) => {
      btn.classList.toggle(
        "slot-selected",
        Boolean(timeVal) && btn.dataset.time === timeVal,
      );
    });
    if (summaryTimeDisplay)
      summaryTimeDisplay.textContent = timeVal
        ? rangeText || timeVal
        : "Chưa chọn";
  }

  function bindSlotButtons() {
    document.querySelectorAll(".js-slot-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        if (!btn.disabled) selectSlot(btn.dataset.time, btn.dataset.range);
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

  function setLoading(loading) {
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
      (s) => s.available || s.state === "BOOKED",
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
      if (availableCount > 0) availableSlotBadge.classList.add("badge-vet");
      else
        availableSlotBadge.classList.add("bg-secondary-subtle", "text-muted");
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
      btn.className = `booking-slot-btn js-slot-btn ${slot.available ? "slot-available" : "slot-booked"}`;
      btn.disabled = !slot.available;
      btn.title = slot.reason || "";
      btn.dataset.time = slot.startTime;
      btn.dataset.range = `${slot.startTime} – ${slot.endTime}`;
      btn.textContent = slot.startTime;
      timeSlotGrid.appendChild(btn);
    });
    bindSlotButtons();
  }

  let slotRequestId = 0;
  let slotAbortController;
  async function fetchSlots() {
    const requestId = ++slotRequestId;
    slotAbortController?.abort();
    slotAbortController = new AbortController();
    syncSummary();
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
    if (activeTab === "MEDICAL" && doctorId) params.set("doctorId", doctorId);

    setLoading(true);
    try {
      const res = await fetch(
        `/api/v1/availability/slots?${params.toString()}`,
        {
          signal: slotAbortController.signal,
          headers: { Accept: "application/json" },
        },
      );
      if (!res.ok) throw new Error("Không thể tải khung giờ trống.");
      const data = await res.json();
      if (requestId !== slotRequestId) return;
      setLoading(false);
      renderSlots(data.slots || [], data.availableCount || 0);
    } catch (err) {
      if (err.name === "AbortError" || requestId !== slotRequestId) return;
      setLoading(false);
      if (slotErrorAlert) {
        slotErrorAlert.textContent = err.message;
        slotErrorAlert.classList.remove("d-none");
      }
      renderSlots([], 0);
    }
  }

  function switchTab(target) {
    activeTab = target;
    const isMedical = target === "MEDICAL";
    tabBtnService.classList.toggle("active", !isMedical);
    tabBtnMedical.classList.toggle("active", isMedical);
    tabPanelService.classList.toggle("d-none", isMedical);
    tabPanelMedical.classList.toggle("d-none", !isMedical);
    if (isMedical) updateMedicalPreview();
    else updateGroomingPreview();
    fetchSlots();
  }

  tabBtnService.addEventListener("click", () => switchTab("SERVICE"));
  tabBtnMedical.addEventListener("click", () => switchTab("MEDICAL"));
  groomingServiceSelect.addEventListener("change", () => {
    updateGroomingPreview();
    fetchSlots();
  });
  specialtySelect.addEventListener("change", () => {
    populateDoctorOptions(specialtySelect.value.trim(), doctorSelect.value);
    fetchSlots();
  });
  doctorSelect.addEventListener("change", () => {
    const opt = doctorSelect.options[doctorSelect.selectedIndex];
    if (opt && opt.value && opt.dataset.specialty) {
      specialtySelect.value = opt.dataset.specialty;
      populateDoctorOptions(opt.dataset.specialty, opt.value);
    }
    fetchSlots();
  });
  vetServiceSelect.addEventListener("change", () => {
    updateMedicalPreview();
    fetchSlots();
  });
  bookingDateInput.addEventListener("change", () => {
    setDateValue(bookingDateInput.value);
    fetchSlots();
  });

  quickDateButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
      let d;
      if (btn.dataset.offset === "next") {
        d = getCurrentDate()
          ? new Date(getCurrentDate() + "T00:00:00")
          : new Date();
        d.setDate(d.getDate() + 1);
      } else {
        d = new Date();
        d.setDate(d.getDate() + parseInt(btn.dataset.offset, 10));
      }
      let iso = formatIsoDate(d);
      if (MIN_DATE && iso < MIN_DATE) iso = MIN_DATE;
      if (MAX_DATE && iso > MAX_DATE) iso = MAX_DATE;
      setDateValue(iso);
      fetchSlots();
    });
  });

  [guestFullName, petName, petSpecies, extraPetNames].forEach((el) => {
    if (el) el.addEventListener("input", syncGuestSummary);
    if (el) el.addEventListener("change", syncGuestSummary);
  });

  if (customerNoteInput && noteCharCount) {
    const updateCnt = () => {
      noteCharCount.textContent = String(customerNoteInput.value.length);
    };
    customerNoteInput.addEventListener("input", updateCnt);
    updateCnt();
  }

  form.addEventListener("submit", (e) => {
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
      guestFullName,
      guestPhone,
      guestEmail,
      petName,
      petSpecies,
    ].forEach((el) => {
      if (el) el.classList.remove("is-invalid");
    });

    const errors = [];
    if (activeTab === "MEDICAL") {
      if (!specialtySelect.value) {
        errors.push("Vui lòng chọn chuyên khoa khám.");
        specialtySelect.classList.add("is-invalid");
      }
      if (!hiddenDoctorId.value) {
        errors.push("Vui lòng chọn bác sĩ khám phụ trách.");
        doctorSelect.classList.add("is-invalid");
      }
      if (!hiddenServiceId.value) {
        errors.push("Vui lòng chọn dịch vụ khám bệnh.");
        vetServiceSelect.classList.add("is-invalid");
      }
    } else {
      if (!hiddenServiceId.value) {
        errors.push("Vui lòng chọn tên dịch vụ.");
        groomingServiceSelect.classList.add("is-invalid");
      }
    }
    if (!hiddenBookingDate.value) {
      errors.push("Vui lòng chọn ngày hẹn.");
      bookingDateInput.classList.add("is-invalid");
    }
    if (!hiddenStartTime.value) {
      errors.push("Vui lòng chọn khung giờ còn trống.");
    }
    if (!guestFullName.value.trim()) {
      errors.push("Vui lòng nhập họ tên chủ nuôi.");
      guestFullName.classList.add("is-invalid");
    }
    if (!/^0\d{9}$/.test(guestPhone.value.trim())) {
      errors.push("Số điện thoại Việt Nam phải gồm 10 chữ số, bắt đầu bằng 0.");
      guestPhone.classList.add("is-invalid");
    }
    const emailVal = guestEmail.value.trim();
    if (emailVal && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailVal)) {
      errors.push("Vui lòng nhập email hợp lệ.");
      guestEmail.classList.add("is-invalid");
    }
    if (!petName.value.trim()) {
      errors.push("Vui lòng nhập tên thú cưng.");
      petName.classList.add("is-invalid");
    }
    if (!petSpecies.value) {
      errors.push("Vui lòng chọn loài thú cưng.");
      petSpecies.classList.add("is-invalid");
    }

    if (errors.length > 0) {
      e.preventDefault();
      clientValidationAlert.innerHTML = `<div class="fw-bold mb-1"><i class="bi bi-exclamation-octagon-fill me-1"></i>Vui lòng điền đầy đủ các thông tin bắt buộc:</div><ul class="mb-0 ps-3">${errors.map((m) => `<li>${m}</li>`).join("")}</ul>`;
      clientValidationAlert.classList.remove("d-none");
      clientValidationAlert.scrollIntoView({
        behavior: "smooth",
        block: "center",
      });
      return;
    }

    clientValidationAlert.classList.add("d-none");
    isSubmitting = true;
    confirmBookingBtn.disabled = true;
    confirmBtnSpinner.classList.remove("d-none");
    confirmBtnIcon.classList.add("d-none");
    confirmBtnText.textContent = "ĐANG XỬ LÝ...";
  });

  updateGroomingPreview();
  updateMedicalPreview();
  populateDoctorOptions(specialtySelect.value.trim(), hiddenDoctorId.value);
  bindSlotButtons();
  syncSummary();
});
