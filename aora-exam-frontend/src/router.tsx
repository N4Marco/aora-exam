import {
  createRootRoute,
  createRoute,
  createRouter,
  Outlet
} from '@tanstack/react-router'
import HomePage from '@/routes/HomePage.tsx'
import { SchoolProfileRoute } from '@/routes/SchoolProfileRoute.tsx'

const rootRoute = createRootRoute({ component: Outlet })

const indexRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/',
  component: HomePage
})

const schoolRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/schools/$schoolSlug',
  component: SchoolProfileRoute
})

const routeTree = rootRoute.addChildren([indexRoute, schoolRoute])

export const router = createRouter({ routeTree })

declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router
  }
}
