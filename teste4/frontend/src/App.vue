<template>
  <div id="app">
    <header class="header">
      <router-link to="/" class="logo">Despesas ANS</router-link>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<style>
:root {
  --color-primary: #b794f6;
  --color-primary-dark: #9f7aea;
  --color-primary-light: #fdfbff;
  --color-primary-muted: #f3ebff;
  --color-primary-border: #e8d5ff;
  --color-text: #4c4168;
  --color-text-muted: #8b7fa8;
}

* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: system-ui, -apple-system, sans-serif;
  background: var(--color-primary-light);
  color: var(--color-text);
  line-height: 1.5;
}

.header {
  background: var(--color-primary-dark);
  padding: 1rem 2rem;
}

.logo {
  color: #fff;
  text-decoration: none;
  font-size: 1.25rem;
  font-weight: 600;
}

.main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
}

h1 {
  font-size: 1.75rem;
  margin-bottom: 1.5rem;
  color: var(--color-primary-dark);
}

h2 {
  font-size: 1.25rem;
  margin-bottom: 1rem;
  color: var(--color-primary);
}

.error-msg {
  background: #fdecea;
  border: 1px solid #f5c6cb;
  color: #721c24;
  padding: 1rem;
  border-radius: 6px;
  margin-bottom: 1rem;
}

.info-msg {
  background: var(--color-primary-muted);
  border: 1px solid var(--color-primary-border);
  color: var(--color-primary-dark);
  padding: 1rem;
  border-radius: 6px;
  margin-bottom: 1rem;
}

.loading {
  color: var(--color-text-muted);
  padding: 1rem 0;
}

.section {
  background: #fff;
  border-radius: 8px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 1px 3px rgba(159, 122, 234, 0.12);
  border: 1px solid var(--color-primary-border);
}

.back-link {
  display: inline-block;
  margin-bottom: 1rem;
  color: var(--color-primary);
  text-decoration: none;
}

.back-link:hover {
  text-decoration: underline;
}
</style>
