# AnyMC Launcher Website

Official landing page and download portal for **AnyMC Launcher** — a simple, modern, and functional launcher for Minecraft: Java Edition.

## Features

- **Modrinth Integration**: Browse and install mods, shaders, and resource packs directly from Modrinth.
- **Efficient Storage**: Shared file caching between installations to save disk space and accelerate downloads.
- **Account Flexibility**: Support for Microsoft, Ely.by, and offline accounts.
- **Mod Loaders**: Built-in support for Fabric, Legacy Fabric, and Forge.
- **Bilingual**: Fully localized in English and Polish (EN / PL).

## Tech Stack

- **Framework**: [SolidStart](https://start.solidjs.com) / [SolidJS](https://www.solidjs.com)
- **Bundler & SSR**: [Vite](https://vite.dev) / [Nitro](https://nitro.build)
- **Styling**: [Tailwind CSS v4](https://tailwindcss.com)

## Getting Started

### Prerequisites

- Node.js `>= 24`
- [pnpm](https://pnpm.io)

### Installation

```bash
pnpm install
```

### Development

Start the development server with hot module reloading:

```bash
pnpm dev
```

### Building for Production

To build the static site for production (optionally specifying a subpath base such as `/anymc/`):

```bash
VITE_BASE=/anymc pnpm build
```

The static output will be generated in `.output/public/`, fully optimized and flattened for static hosting servers (e.g. GitHub Pages).

## Deployment

Automated deployments to **GitHub Pages** are configured via GitHub Actions in [.github/workflows/deploy.yml](.github/workflows/deploy.yml). Any push to the `main` branch automatically builds and deploys the site.
