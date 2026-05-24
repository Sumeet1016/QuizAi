import { createSlice } from "@reduxjs/toolkit";

const uiSlice = createSlice({
  name: "ui",
  initialState: {
    sidebarOpen: true,
    darkMode: localStorage.getItem("quizai_theme") === "dark",
    activeModal: null,
    modalData: null,
  },
  reducers: {
    toggleSidebar(state) {
      state.sidebarOpen = !state.sidebarOpen;
    },
    setSidebar(state, action) {
      state.sidebarOpen = action.payload;
    },
    toggleDarkMode(state) {
      state.darkMode = !state.darkMode;
      localStorage.setItem("quizai_theme", state.darkMode ? "dark" : "light");
      document.documentElement.classList.toggle("dark", state.darkMode);
    },
    openModal(state, action) {
      state.activeModal = action.payload.modal;
      state.modalData = action.payload.data || null;
    },
    closeModal(state) {
      state.activeModal = null;
      state.modalData = null;
    },
  },
});

export const {
  toggleSidebar,
  setSidebar,
  toggleDarkMode,
  openModal,
  closeModal,
} = uiSlice.actions;

export default uiSlice.reducer;
