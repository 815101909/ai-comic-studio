# AI Comic Frontend (Vue 3 + Webpack)

This project is a Vue 3 implementation of the AI Comic Platform frontend, built with Webpack (no Vite) as requested.

## Project Setup

```bash
# Install dependencies
npm install

# Serve with hot reload at localhost:3000
npm start

# Build for production
npm run build
```

## Structure

- `src/views`: Page components (Home, Create)
- `src/components`: Reusable components
  - `ui`: Basic UI components (Button, Input, etc.)
  - `create`: Components for the creation workflow
  - `home`: Components for the landing page
- `src/assets`: Static assets and global styles (Tailwind)

## Tech Stack

- Vue 3 (Composition API)
- Webpack 5
- Tailwind CSS
- Vue Router 4
