"use client"

import { useEffect, useState } from "react"
import { useAuth } from "@/contexts/AuthContext"
import { useTheme } from "@/contexts/ThemeContext"
import { useRouter } from "next/navigation"
import { DashboardNavigation } from "@/components/dashboard-navigation"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { Plus, Eye, FileText, Trash2, Edit } from "lucide-react"
import Link from "next/link"
import { medicalDocumentAPI, MedicalDocument } from "@/lib/api"

export default function DoctorDocumentsPage() {
  const { user, loading } = useAuth()
  const { themeColors } = useTheme()
  const router = useRouter()
  const [docs, setDocs] = useState<MedicalDocument[]>([])
  const [fetching, setFetching] = useState(false)
  const [filters, setFilters] = useState({
    firstName: "",
    lastName: "",
    registrationNumber: "",
    jobTitle: "",
    gender: "ALL",
  })
  const [sortBy, setSortBy] = useState<string>("createdAtDesc")

  const getThemeColor = (shade: keyof typeof themeColors.colors.primary) => themeColors.colors.primary[shade]

  const handleDelete = async (documentId: number, employeeName: string) => {
    if (!confirm(`Êtes-vous sûr de vouloir supprimer le document de ${employeeName} ? Cette action est irréversible.`)) {
      return
    }

    try {
      await medicalDocumentAPI.deleteById(documentId)
      setDocs(docs.filter(d => d.id !== documentId))
      alert('Document supprimé avec succès')
    } catch (error) {
      console.error('Erreur lors de la suppression:', error)
      alert('Erreur lors de la suppression du document')
    }
  }

  useEffect(() => {
    if (!loading && !user) {
      router.replace("/login")
    } else if (!loading && user && !user.roles.includes("MEDECIN_TRAVAIL")) {
      router.replace("/403")
    } else if (!loading && user) {
      load()
    }
  }, [user, loading])

  const load = async () => {
    setFetching(true)
    try {
      const res = await medicalDocumentAPI.getAll()
      setDocs(res.data || [])
    } catch (e) {
      setDocs([])
    } finally {
      setFetching(false)
    }
  }

  const runSearch = async () => {
    setFetching(true)
    try {
      // Build params without empty values
      const params: any = {}
      Object.entries(filters).forEach(([k, v]) => {
        if (!v) return
        if (k === 'gender') {
          if (v !== 'ALL') params[k] = v
        } else {
          params[k] = v
        }
      })
      const res = await medicalDocumentAPI.search(params)
      setDocs(res.data || [])
    } catch (e) {
      setDocs([])
    } finally {
      setFetching(false)
    }
  }

  const applySort = (rows: MedicalDocument[]) => {
    const sorted = [...rows]
    switch (sortBy) {
      case "nameAsc":
        sorted.sort((a,b) => (`${a.lastName||''} ${a.firstName||''}`).localeCompare(`${b.lastName||''} ${b.firstName||''}`))
        break
      case "nameDesc":
        sorted.sort((a,b) => (`${b.lastName||''} ${b.firstName||''}`).localeCompare(`${a.lastName||''} ${a.firstName||''}`))
        break
      case "birthAsc":
        sorted.sort((a,b) => new Date(a.birthDate || 0).getTime() - new Date(b.birthDate || 0).getTime())
        break
      case "birthDesc":
        sorted.sort((a,b) => new Date(b.birthDate || 0).getTime() - new Date(a.birthDate || 0).getTime())
        break
      case "createdAtDesc":
      default:
        // fallback: keep original order (assumed recent first)
        break
    }
    return sorted
  }

  if (loading) return null
  if (!user) return null

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 dark:from-slate-900 dark:via-slate-800 dark:to-slate-950">
      <DashboardNavigation userRole={user.roles[0]} currentPage="documents-medecin" />

      <div className="container mx-auto px-4 py-8 max-w-7xl">
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center gap-3">
            <div
              className="h-10 w-10 rounded-xl flex items-center justify-center shadow-md"
              style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
            >
              <FileText className="h-5 w-5 text-white" />
            </div>
            <h1 className="text-2xl font-bold text-slate-900 dark:text-slate-100">Documents médicaux</h1>
          </div>
          <div className="flex gap-2">
            <Button
              variant="outline"
              onClick={load}
              disabled={fetching}
              className="border-slate-300 dark:border-slate-600"
            >
              Actualiser
            </Button>
            <Link href="/dashboard-medecin/documents/nouveau">
              <Button
                className="text-white"
                style={{
                  background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})`,
                  boxShadow: `0 10px 25px -3px ${getThemeColor(500)}40, 0 4px 6px -2px ${getThemeColor(500)}20`
                }}
              >
                <Plus className="h-4 w-4 mr-2" /> Nouveau document
              </Button>
            </Link>
          </div>
        </div>

        <Card className="bg-white/90 dark:bg-slate-800/90 backdrop-blur-sm border-0 shadow-lg hover:shadow-xl transition-all duration-300">
          <CardHeader>
            <CardTitle className="text-slate-900 dark:text-slate-100">Liste des documents</CardTitle>
          </CardHeader>
          <CardContent>
            {/* Filters & sort */}
            <div className="mb-6 space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                <div>
                  <Label className="text-slate-700 dark:text-slate-300 font-medium mb-2 block">Prénom</Label>
                  <input 
                    className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                    value={filters.firstName} 
                    onChange={e => setFilters({ ...filters, firstName: e.target.value })} 
                    placeholder="Rechercher par prénom"
                  />
                </div>
                <div>
                  <Label className="text-slate-700 dark:text-slate-300 font-medium mb-2 block">Nom</Label>
                  <input 
                    className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                    value={filters.lastName} 
                    onChange={e => setFilters({ ...filters, lastName: e.target.value })} 
                    placeholder="Rechercher par nom"
                  />
                </div>
                <div>
                  <Label className="text-slate-700 dark:text-slate-300 font-medium mb-2 block">Matricule</Label>
                  <input 
                    className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                    value={filters.registrationNumber} 
                    onChange={e => setFilters({ ...filters, registrationNumber: e.target.value })} 
                    placeholder="Rechercher par matricule"
                  />
                </div>
                <div>
                  <Label className="text-slate-700 dark:text-slate-300 font-medium mb-2 block">Poste</Label>
                  <input 
                    className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                    value={filters.jobTitle} 
                    onChange={e => setFilters({ ...filters, jobTitle: e.target.value })} 
                    placeholder="Rechercher par poste"
                  />
                </div>
                <div>
                  <Label className="text-slate-700 dark:text-slate-300 font-medium mb-2 block">Genre</Label>
                  <Select value={filters.gender} onValueChange={v => setFilters({ ...filters, gender: v })}>
                    <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors">
                      <SelectValue placeholder="Sélectionner le genre" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="ALL">Tous</SelectItem>
                      <SelectItem value="Male">Homme</SelectItem>
                      <SelectItem value="Female">Femme</SelectItem>
                      <SelectItem value="Other">Autre</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </div>
              
              <div className="flex flex-wrap items-center gap-4">
                <Button
                  variant="outline"
                  onClick={() => { setFilters({ firstName: "", lastName: "", registrationNumber: "", jobTitle: "", gender: "ALL" }); load(); }}
                  className="border-slate-300 dark:border-slate-600 hover:bg-slate-50 dark:hover:bg-slate-700 transition-colors px-6 py-2"
                >
                  Réinitialiser
                </Button>
                <Button
                  onClick={runSearch}
                  className="text-white px-6 py-2 shadow-md hover:shadow-lg transition-all duration-200"
                  style={{ 
                    background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})`,
                    boxShadow: `0 4px 12px ${getThemeColor(500)}40`
                  }}
                  disabled={fetching}
                >
                  {fetching ? 'Recherche...' : 'Rechercher'}
                </Button>
                <div className="ml-auto">
                  <Label className="text-slate-700 dark:text-slate-300 font-medium mb-2 block">Trier par</Label>
                  <Select value={sortBy} onValueChange={v => setSortBy(v)}>
                    <SelectTrigger className="w-full min-w-[200px] p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors">
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="createdAtDesc">Récents d'abord</SelectItem>
                      <SelectItem value="nameAsc">Nom A→Z</SelectItem>
                      <SelectItem value="nameDesc">Nom Z→A</SelectItem>
                      <SelectItem value="birthAsc">Date naissance ↑</SelectItem>
                      <SelectItem value="birthDesc">Date naissance ↓</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </div>
            </div>
            {fetching ? (
              <div className="py-10 text-center text-sm text-slate-500">Chargement...</div>
            ) : docs.length === 0 ? (
              <div className="py-10 text-center text-sm text-slate-500">Aucun document</div>
            ) : (
              <Table className="overflow-hidden rounded-xl">
                <TableHeader>
                  <TableRow className="bg-gradient-to-r" style={{ background: `linear-gradient(135deg, ${getThemeColor(50)}, ${getThemeColor(100)})` }}>
                    <TableHead className="text-slate-700 dark:text-slate-200">Numéro Dossier</TableHead>
                    <TableHead className="text-slate-700 dark:text-slate-200">Nom</TableHead>
                    <TableHead className="text-slate-700 dark:text-slate-200">Genre</TableHead>
                    <TableHead className="text-slate-700 dark:text-slate-200">Matricule</TableHead>
                    <TableHead className="text-slate-700 dark:text-slate-200">Poste</TableHead>
                    <TableHead className="text-slate-700 dark:text-slate-200 text-right">Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {applySort(docs).map((d) => (
                    <TableRow key={d.id} className="hover:bg-slate-50 dark:hover:bg-slate-700/50">
                      <TableCell>{d.id}</TableCell>
                      <TableCell>{d.firstName} {d.lastName}</TableCell>
                      <TableCell>{d.gender || '—'}</TableCell>
                      <TableCell>{d.registrationNumber || '—'}</TableCell>
                      <TableCell>{d.jobTitle || '—'}</TableCell>
                      <TableCell className="text-right">
                        <div className="flex gap-2 justify-end">
                          <Link href={`/dashboard-medecin/documents/${d.id}`}>
                            <Button size="sm" variant="outline" className="border-slate-300 dark:border-slate-600">
                              <Eye className="h-4 w-4 mr-1"/>Voir
                            </Button>
                          </Link>
                          <Link href={`/dashboard-medecin/documents/${d.id}/modifier`}>
                            <Button size="sm" variant="outline" className="border-slate-300 dark:border-slate-600">
                              <Edit className="h-4 w-4 mr-1"/>Modifier
                            </Button>
                          </Link>
                          <Button 
                            size="sm" 
                            variant="outline" 
                            className="border-red-300 dark:border-red-600 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20"
                            onClick={() => handleDelete(d.id, `${d.firstName} ${d.lastName}`)}
                          >
                            <Trash2 className="h-4 w-4 mr-1"/>Supprimer
                          </Button>
                        </div>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
