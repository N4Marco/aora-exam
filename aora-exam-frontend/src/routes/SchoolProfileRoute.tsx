import { getRouteApi } from '@tanstack/react-router'
import { SchoolProfilePage } from '@/features/school-profile/components/SchoolProfilePage.tsx'

const routeApi = getRouteApi('/schools/$schoolSlug')

export function SchoolProfileRoute() {
  const { schoolSlug } = routeApi.useParams()

  return <SchoolProfilePage schoolSlug={schoolSlug} />
}
