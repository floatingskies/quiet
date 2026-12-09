"use strict";

(() => {
  const root = document.documentElement;
  const themeToggle = document.querySelector(".theme-toggle");
  const menuToggle = document.querySelector(".menu-toggle");
  const siteNav = document.querySelector("#site-nav");
  const themeColor = document.querySelector('meta[name="theme-color"]');

  const savedTheme = (() => {
    try {
      return localStorage.getItem("quiet-site-theme");
    } catch {
      return null;
    }
  })();
  const initialTheme = savedTheme === "dark" || savedTheme === "light"
    ? savedTheme
    : (window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light");

  function applyTheme(theme) {
    root.dataset.theme = theme;
    themeToggle.setAttribute("aria-label", theme === "dark" ? "Ativar tema claro" : "Ativar tema escuro");
    themeColor.setAttribute("content", theme === "dark" ? "#111a15" : "#f6f7f4");
  }

  applyTheme(initialTheme);

  themeToggle.addEventListener("click", () => {
    const nextTheme = root.dataset.theme === "dark" ? "light" : "dark";
    applyTheme(nextTheme);
    try {
      localStorage.setItem("quiet-site-theme", nextTheme);
    } catch {
      // Theme switching remains available when storage is disabled.
    }
  });

  function setMenuOpen(isOpen) {
    menuToggle.setAttribute("aria-expanded", String(isOpen));
    menuToggle.setAttribute("aria-label", isOpen ? "Fechar menu" : "Abrir menu");
    siteNav.classList.toggle("is-open", isOpen);
  }

  menuToggle.addEventListener("click", () => {
    setMenuOpen(menuToggle.getAttribute("aria-expanded") !== "true");
  });

  siteNav.addEventListener("click", (event) => {
    if (event.target.closest("a")) setMenuOpen(false);
  });

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && menuToggle.getAttribute("aria-expanded") === "true") {
      setMenuOpen(false);
      menuToggle.focus();
    }
  });

  const desktopLayout = window.matchMedia("(min-width: 701px)");
  const closeMenuOnDesktop = (event) => {
    if (event.matches) setMenuOpen(false);
  };
  if (typeof desktopLayout.addEventListener === "function") {
    desktopLayout.addEventListener("change", closeMenuOnDesktop);
  } else {
    desktopLayout.addListener(closeMenuOnDesktop);
  }
})();
