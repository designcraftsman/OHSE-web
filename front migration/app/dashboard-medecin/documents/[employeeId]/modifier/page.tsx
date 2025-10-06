"use client"

import { useEffect, useState, useRef } from "react"
import { useParams, useRouter } from "next/navigation"
import { useAuth } from "@/contexts/AuthContext"
import { useTheme } from "@/contexts/ThemeContext"
import { DashboardNavigation } from "@/components/dashboard-navigation"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import { Collapsible, CollapsibleContent, CollapsibleTrigger } from "@/components/ui/collapsible"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { medicalDocumentAPI, CreateMedicalDocumentData } from "@/lib/api"
import { Eye, Upload, RefreshCw, Download, ChevronDown, ChevronRight, Trash2, Plus } from "lucide-react"

export default function EditMedicalDocumentPage() {
  const params = useParams<{ employeeId: string }>() as any
  const documentId = Number(params?.employeeId)
  const { user, loading } = useAuth()
  const { themeColors } = useTheme()
  const router = useRouter()

  const [saving, setSaving] = useState(false)
  const [form, setForm] = useState<CreateMedicalDocumentData | null>(null)
  const [uploading, setUploading] = useState(false)
  const [files, setFiles] = useState<Array<{fileName: string; gridFsId: string; contentType?: string}>>([])
  const [filesLoading, setFilesLoading] = useState(false)
  const [selectedFiles, setSelectedFiles] = useState<File[]>([])
  const fileInputRef = useRef<HTMLInputElement>(null)
  const [dragActive, setDragActive] = useState(false)

  // State for collapsible sections
  const [openSections, setOpenSections] = useState({
    identity: true,
    personalHistory: false,
    familyHistory: false,
    workHistory: false,
    workRecord: false,
    medicalExams: false,
    radiologicalExams: false,
    medicalConclusions: false,
    doctorObservations: false,
    attachedFiles: false,
    medicalPlan: false,
  })

  const toggleSection = (section: string) => {
    setOpenSections(prev => ({
      ...prev,
      [section]: !prev[section as keyof typeof prev]
    }))
  }

  const handleFileSelect = async (files: FileList | null) => {
    if (!files) return
    const validFiles = Array.from(files).filter(file => {
      const validTypes = [
        'application/pdf',
        'application/msword',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        'image/jpeg',
        'image/png',
        'image/gif'
      ]
      const maxSize = 10 * 1024 * 1024 // 10MB
      return validTypes.includes(file.type) && file.size <= maxSize
    })
    if (validFiles.length > 0) {
      setUploading(true)
      try {
        const fileList = new DataTransfer()
        validFiles.forEach(file => fileList.items.add(file))
        await onUpload(fileList.files)
        setSelectedFiles([])
        await loadFiles()
      } catch (e) {
        console.error('Upload error:', e)
        alert('Erreur lors du téléchargement des fichiers')
      } finally {
        setUploading(false)
      }
    }
  }

  // Drag and drop handlers
  const handleDrag = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault()
    e.stopPropagation()
    if (e.type === 'dragenter' || e.type === 'dragover') setDragActive(true)
    else if (e.type === 'dragleave') setDragActive(false)
  }
  const handleDrop = (e: React.DragEvent<HTMLDivElement>) => {
    e.preventDefault()
    e.stopPropagation()
    setDragActive(false)
    if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
      handleFileSelect(e.dataTransfer.files)
    }
  }
  const handleBoxClick = () => {
    fileInputRef.current?.click()
  }

  const removeSelectedFile = (index: number) => {
    setSelectedFiles(prev => prev.filter((_, i) => i !== index))
  }

  useEffect(() => {
    if (!loading && !user) router.replace("/login")
    else if (!loading && user && !user.roles.includes("MEDECIN_TRAVAIL")) router.replace("/403")
  else if (!loading && user && documentId) { load(); }
  }, [user, loading, documentId])

  const load = async () => {
    try {
  const res = await medicalDocumentAPI.getById(documentId)
      const data = res.data
  const fileObjs = (data?.additionalFiles || []).filter(f => f && f.gridFsId) // Only files with gridFsId can be deleted
  setFiles(fileObjs)
      setForm({
        id: data.id || 0,
        firstName: data.firstName || '',
        lastName: data.lastName || '',
        identityNumber: data.identityNumber || '',
        phone: data.phone || '',
        familyHistoryNote: data.familyHistoryNote || '',
        entryDateToCompany: data.entryDateToCompany || '',
        gender: data.gender || '',
        birthLocation: data.birthLocation || '',
        birthDate: data.birthDate || '',
        jobTitle: data.jobTitle || '',
        registrationNumber: data.registrationNumber || '',
        congenitalDisorders: data.congenitalDisorders || '',
        diseases: data.diseases || '',
        surgicalInterventions: data.surgicalInterventions || '',
        workAccidents: data.workAccidents || '',
        otherAccidents: data.otherAccidents || '',
        nonCompensableOccupationalDiseases: data.nonCompensableOccupationalDiseases || '',
        compensableOccupationalDiseases: data.compensableOccupationalDiseases || '',
        poisoningOtherThanOccupationalPoisonings: data.poisoningOtherThanOccupationalPoisonings || '',
        ascendantsHistory: data.ascendantsHistory || '',
        spouseHistory: data.spouseHistory || '',
        childrenHistory: data.childrenHistory || '',
        collateralsHistory: data.collateralsHistory || '',
        medicalExaminationDate: data.medicalExaminationDate || '',
        doctor: data.doctor || '',
        teeth: data.teeth || '',
        integuments: data.integuments || '',
        height: data.height !== undefined && data.height !== null ? data.height : '',
        weight: data.weight !== undefined && data.weight !== null ? data.weight : '',
        leftEarHearing: data.leftEarHearing || '',
        rightEarHearing: data.rightEarHearing || '',
        leftEyeFarVision: data.leftEyeFarVision || '',
        rightEyeFarVision: data.rightEyeFarVision || '',
        leftEyeNearVision: data.leftEyeNearVision || '',
        rightEyeNearVision: data.rightEyeNearVision || '',
        musculoskeletalSystem: data.musculoskeletalSystem || '',
        respiratorySystem: {
          rhino: data.respiratorySystem?.rhino || '',
          pharynx: data.respiratorySystem?.pharynx || '',
          lungs: data.respiratorySystem?.lungs || '',
          pleura: data.respiratorySystem?.pleura || '',
        },
        circulatorySystem: {
          heartAndVessels: data.circulatorySystem?.heartAndVessels || '',
          pulse: data.circulatorySystem?.pulse || '',
          bloodPressure: data.circulatorySystem?.bloodPressure || '',
          varicoseVeins: data.circulatorySystem?.varicoseVeins || '',
        },
        spleen: data.spleen || '',
        lymphNodes: data.lymphNodes || '',
        endocrinesGlands: data.endocrinesGlands || '',
        neuropsyche: data.neuropsyche || '',
        tremor: data.tremor || '',
        balance: data.balance || '',
        tendons: data.tendons || '',
        eyepieces: data.eyepieces || '',
        contagiousDiseases: data.contagiousDiseases || '',
        serologicalReactions: data.serologicalReactions || '',
        specialExaminations: Array.isArray(data.specialExaminations) ? data.specialExaminations : [],
        vaccinations: Array.isArray(data.vaccinations) ? data.vaccinations : [],
        radiologicalExamination: data.radiologicalExamination || '',
        workAbility: data.workAbility || '',
        subjectPresenting: data.subjectPresenting || '',
        medicalConclusions: data.medicalConclusions || '',
        doctorObservations: data.doctorObservations || '',
        bloodType: data.bloodType || '',
        bloodSign: data.bloodSign || '',
        workHistory: Array.isArray(data.workHistory) ? data.workHistory : [],
        abdomenDetails: {
          stomach: data.abdomenDetails?.stomach || '',
          intestines: data.abdomenDetails?.intestines || '',
          liver: data.abdomenDetails?.liver || '',
          walls: data.abdomenDetails?.walls || '',
          hernias: data.abdomenDetails?.hernias || '',
          ptosis: data.abdomenDetails?.ptosis || '',
        },
        genitourinarySystemDetails: {
          urinary: data.genitourinarySystemDetails?.urinary || '',
          genital: data.genitourinarySystemDetails?.genital || '',
          albumin: data.genitourinarySystemDetails?.albumin || '',
          sugar: data.genitourinarySystemDetails?.sugar || '',
          period: data.genitourinarySystemDetails?.period || '',
        },
        workRecord: {
          biometry: {
            height: data.workRecord?.biometry?.height || '',
            chestCircumference: data.workRecord?.biometry?.chestCircumference || '',
            weight: data.workRecord?.biometry?.weight || '',
            biometricCode: Array.isArray(data.workRecord?.biometry?.biometricCode) ? data.workRecord.biometry.biometricCode : []
          },
          sensoryOrgans: {
            vision: {
              near: data.workRecord?.sensoryOrgans?.vision?.near || '',
              far: data.workRecord?.sensoryOrgans?.vision?.far || '',
              colors: data.workRecord?.sensoryOrgans?.vision?.colors || ''
            },
            hearing: data.workRecord?.sensoryOrgans?.hearing || '',
            balance: data.workRecord?.sensoryOrgans?.balance || '',
            abilityToStand: data.workRecord?.sensoryOrgans?.abilityToStand || '',
            movementsTrunk: data.workRecord?.sensoryOrgans?.movementsTrunk || '',
            movementsPelvis: data.workRecord?.sensoryOrgans?.movementsPelvis || '',
            muscularStrengthTrunk: data.workRecord?.sensoryOrgans?.muscularStrengthTrunk || '',
            muscularStrengthPelvis: data.workRecord?.sensoryOrgans?.muscularStrengthPelvis || '',
            observationCode: Array.isArray(data.workRecord?.sensoryOrgans?.observationCode) ? data.workRecord.sensoryOrgans.observationCode : []
          },
          toleranceToAgents: {
            mechanical: data.workRecord?.toleranceToAgents?.mechanical || '',
            physicalTolerance: data.workRecord?.toleranceToAgents?.physicalTolerance || '',
            physicalIntolerance: data.workRecord?.toleranceToAgents?.physicalIntolerance || '',
            chemicalSkinIrritants: data.workRecord?.toleranceToAgents?.chemicalSkinIrritants || '',
            chemicalRespiratoryIrritants: data.workRecord?.toleranceToAgents?.chemicalRespiratoryIrritants || '',
            chemicalToxicAgents: data.workRecord?.toleranceToAgents?.chemicalToxicAgents || ''
          },
          workConditions: {
            workingHours: data.workRecord?.workConditions?.workingHours || '',
            travelRequirements: data.workRecord?.workConditions?.travelRequirements || '',
            generalAssessment: data.workRecord?.workConditions?.generalAssessment || '',
            conclusion: data.workRecord?.workConditions?.conclusion || ''
          },
          psychotechnical: {
            fatigueOutsideWork: data.workRecord?.psychotechnical?.fatigueOutsideWork || '',
            educationLevel: data.workRecord?.psychotechnical?.educationLevel || '',
            apprenticeship: data.workRecord?.psychotechnical?.apprenticeship || '',
            certificateCAP: data.workRecord?.psychotechnical?.certificateCAP || '',
            personalInterests: data.workRecord?.psychotechnical?.personalInterests || '',
            monotonousWorkTolerance: data.workRecord?.psychotechnical?.monotonousWorkTolerance || '',
            attentionWork: data.workRecord?.psychotechnical?.attentionWork || '',
            machineWork: data.workRecord?.psychotechnical?.machineWork || '',
            responsibilityAcceptance: data.workRecord?.psychotechnical?.responsibilityAcceptance || '',
            technicalImprovementDesire: data.workRecord?.psychotechnical?.technicalImprovementDesire || '',
            psychotechnicalExam: {
              date: data.workRecord?.psychotechnical?.psychotechnicalExam?.date || '',
              location: data.workRecord?.psychotechnical?.psychotechnicalExam?.location || '',
              examNumber: data.workRecord?.psychotechnical?.psychotechnicalExam?.examNumber || ''
            }
          },
          jobHistory: Array.isArray(data.workRecord?.jobHistory) ? data.workRecord.jobHistory : []
        },
      })
    } catch (e) {
      setForm(null)
    }
  }

  const loadFiles = async () => {
    setFilesLoading(true)
    try {
      const res = await medicalDocumentAPI.getById(documentId)
      const fileObjs = (res.data?.additionalFiles || []).filter((f: any) => f && f.gridFsId)
      setFiles(fileObjs)
    } catch (e) {
      setFiles([])
    } finally {
      setFilesLoading(false)
    }
  }

  const onUpload = async (fileList: FileList | null) => {
    if (!fileList || fileList.length === 0) return
    setUploading(true)
    try {
      await medicalDocumentAPI.uploadFiles(documentId, fileList)
      await loadFiles()
    } catch (e) {
      // optionally toast
    } finally {
      setUploading(false)
    }
  }

  const handleChange = (name: string, value: any) => {
    setForm(prev => {
      if (!prev) return prev;
      if (name.includes('.')) {
        const [parent, child] = name.split('.');
        return {
          ...prev,
          [parent]: {
            ...(prev as any)[parent],
            [child]: value
          }
        };
      } else {
        return {
          ...prev,
          [name]: value
        };
      }
    });
  }

  const handleDeleteFiles = async (filesToDelete: Array<{fileName: string; gridFsId: string; contentType?: string}>) => {
    if (filesToDelete.length === 0) return;
    
    if (!confirm(`Êtes-vous sûr de vouloir supprimer ${filesToDelete.length} fichier(s) ? Cette action est irréversible.`)) {
      return;
    }

    try {
      await medicalDocumentAPI.deleteFiles(documentId, filesToDelete);
      setFiles(files.filter(f => !filesToDelete.some(del => del.fileName === f.fileName)));
      alert('Fichiers supprimés avec succès');
    } catch (error) {
      console.error('Erreur lors de la suppression des fichiers:', error);
      alert('Erreur lors de la suppression des fichiers');
    }
  }

  const handleDeleteSingleFile = async (file: {fileName: string; gridFsId: string; contentType?: string}) => {
    await handleDeleteFiles([file]);
  }

  const handleSubmit = async () => {
    if (!form) return;
    setSaving(true);
    try {
      const payload = {
        id: form.id,
        firstName: form.firstName || '',
        lastName: form.lastName || '',
        identityNumber: form.identityNumber || '',
        phone: form.phone || '',
        familyHistoryNote: form.familyHistoryNote || '',
        entryDateToCompany: form.entryDateToCompany || '',
        gender: form.gender || '',
        birthLocation: form.birthLocation || '',
        birthDate: form.birthDate || '',
        jobTitle: form.jobTitle || '',
        registrationNumber: form.registrationNumber || '',
        congenitalDisorders: form.congenitalDisorders || '',
        diseases: form.diseases || '',
        surgicalInterventions: form.surgicalInterventions || '',
        workAccidents: form.workAccidents || '',
        otherAccidents: form.otherAccidents || '',
        nonCompensableOccupationalDiseases: form.nonCompensableOccupationalDiseases || '',
        compensableOccupationalDiseases: form.compensableOccupationalDiseases || '',
        poisoningOtherThanOccupationalPoisonings: form.poisoningOtherThanOccupationalPoisonings || '',
        ascendantsHistory: form.ascendantsHistory || '',
        spouseHistory: form.spouseHistory || '',
        childrenHistory: form.childrenHistory || '',
        collateralsHistory: form.collateralsHistory || '',
        medicalExaminationDate: form.medicalExaminationDate || '',
        doctor: form.doctor || '',
        teeth: form.teeth || '',
        integuments: form.integuments || '',
        height: form.height !== '' && form.height !== undefined ? Number(form.height) : 0,
        weight: form.weight !== '' && form.weight !== undefined ? Number(form.weight) : 0,
        leftEarHearing: form.leftEarHearing || '',
        rightEarHearing: form.rightEarHearing || '',
        leftEyeFarVision: form.leftEyeFarVision || '',
        rightEyeFarVision: form.rightEyeFarVision || '',
        leftEyeNearVision: form.leftEyeNearVision || '',
        rightEyeNearVision: form.rightEyeNearVision || '',
        musculoskeletalSystem: form.musculoskeletalSystem || '',
        respiratorySystem: {
          rhino: form.respiratorySystem?.rhino || '',
          pharynx: form.respiratorySystem?.pharynx || '',
          lungs: form.respiratorySystem?.lungs || '',
          pleura: form.respiratorySystem?.pleura || '',
        },
        circulatorySystem: {
          heartAndVessels: form.circulatorySystem?.heartAndVessels || '',
          pulse: form.circulatorySystem?.pulse || '',
          bloodPressure: form.circulatorySystem?.bloodPressure || '',
          varicoseVeins: form.circulatorySystem?.varicoseVeins || '',
        },
        spleen: form.spleen || '',
        lymphNodes: form.lymphNodes || '',
        endocrinesGlands: form.endocrinesGlands || '',
        neuropsyche: form.neuropsyche || '',
        tremor: form.tremor || '',
        balance: form.balance || '',
        tendons: form.tendons || '',
        eyepieces: form.eyepieces || '',
        contagiousDiseases: form.contagiousDiseases || '',
        serologicalReactions: form.serologicalReactions || '',
        specialExaminations: Array.isArray(form.specialExaminations) ? form.specialExaminations : [],
        vaccinations: Array.isArray(form.vaccinations) ? form.vaccinations : [],
        radiologicalExamination: form.radiologicalExamination || '',
        workAbility: form.workAbility || '',
        subjectPresenting: form.subjectPresenting || '',
        medicalConclusions: form.medicalConclusions || '',
        doctorObservations: form.doctorObservations || '',
        bloodType: form.bloodType || '',
        bloodSign: form.bloodSign || '',
        workHistory: Array.isArray(form.workHistory) ? form.workHistory : [],
        abdomenDetails: {
          stomach: form.abdomenDetails?.stomach || '',
          intestines: form.abdomenDetails?.intestines || '',
          liver: form.abdomenDetails?.liver || '',
          walls: form.abdomenDetails?.walls || '',
          hernias: form.abdomenDetails?.hernias || '',
          ptosis: form.abdomenDetails?.ptosis || '',
        },
        genitourinarySystemDetails: {
          urinary: form.genitourinarySystemDetails?.urinary || '',
          genital: form.genitourinarySystemDetails?.genital || '',
          albumin: form.genitourinarySystemDetails?.albumin || '',
          sugar: form.genitourinarySystemDetails?.sugar || '',
          period: form.genitourinarySystemDetails?.period || '',
        },
        workRecord: form.workRecord || {
          biometry: {
            height: '',
            chestCircumference: '',
            weight: '',
            biometricCode: []
          },
          sensoryOrgans: {
            vision: { near: '', far: '', colors: '' },
            hearing: '',
            balance: '',
            abilityToStand: '',
            movementsTrunk: '',
            movementsPelvis: '',
            muscularStrengthTrunk: '',
            muscularStrengthPelvis: '',
            observationCode: []
          },
          toleranceToAgents: {
            mechanical: '',
            physicalTolerance: '',
            physicalIntolerance: '',
            chemicalSkinIrritants: '',
            chemicalRespiratoryIrritants: '',
            chemicalToxicAgents: ''
          },
          workConditions: {
            workingHours: '',
            travelRequirements: '',
            generalAssessment: '',
            conclusion: ''
          },
          psychotechnical: {
            fatigueOutsideWork: '',
            educationLevel: '',
            apprenticeship: '',
            certificateCAP: '',
            personalInterests: '',
            monotonousWorkTolerance: '',
            attentionWork: '',
            machineWork: '',
            responsibilityAcceptance: '',
            technicalImprovementDesire: '',
            psychotechnicalExam: {
              date: '',
              location: '',
              examNumber: ''
            }
          },
          jobHistory: []
        },
      };
      await medicalDocumentAPI.updateById(documentId, payload);
      router.push(`/dashboard-medecin/documents/${documentId}`);
    } catch (e) {
      // optionally toast
    } finally {
      setSaving(false);
    }
  }

  if (loading || !user) return null

  const getThemeColor = (s: keyof typeof themeColors.colors.primary) => themeColors.colors.primary[s]

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-white to-slate-100 dark:from-slate-900 dark:via-slate-800 dark:to-slate-950">
      <DashboardNavigation userRole={user.roles[0]} currentPage="documents-medecin" />
      <div className="container mx-auto px-4 py-8 max-w-5xl">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-2xl font-bold text-slate-900 dark:text-slate-100">Modifier document #{documentId}</h1>
          <Button
            onClick={handleSubmit}
            disabled={saving || !form}
            className="text-white"
            style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
          >
            {saving ? 'Enregistrement...' : 'Enregistrer'}
          </Button>
        </div>

        <Card className="bg-white/90 dark:bg-slate-800/90 backdrop-blur-sm border-0 shadow-lg">
          <CardHeader>
            <CardTitle className="text-slate-900 dark:text-slate-100">Informations</CardTitle>
          </CardHeader>
          <CardContent className="space-y-6">
            {!form ? (
              <div className="py-10 text-center text-sm text-slate-500">Chargement...</div>
            ) : (
              <>
                {/* Identité & emploi */}
                <Collapsible open={openSections.identity} onOpenChange={() => toggleSection('identity')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Identité & emploi</span>
                    {openSections.identity ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div>
                        <Label htmlFor="firstName">Prénom</Label>
                        <input 
                          id="firstName" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.firstName || ''} 
                          onChange={e => handleChange('firstName', e.target.value)} 
                          placeholder="Prénom"
                        />
                      </div>
                      <div>
                        <Label htmlFor="lastName">Nom</Label>
                        <input 
                          id="lastName" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.lastName || ''} 
                          onChange={e => handleChange('lastName', e.target.value)} 
                          placeholder="Nom"
                        />
                      </div>
                      <div>
                        <Label htmlFor="identityNumber">CIN</Label>
                        <input 
                          id="identityNumber" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.identityNumber || ''} 
                          onChange={e => handleChange('identityNumber', e.target.value)} 
                          placeholder="CIN"
                        />
                      </div>
                      <div>
                        <Label htmlFor="phone">Téléphone</Label>
                        <input 
                          id="phone" 
                          type="tel" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.phone || ''} 
                          onChange={e => handleChange('phone', e.target.value)} 
                          placeholder="Téléphone"
                        />
                      </div>
                      <div>
                        <Label>Genre</Label>
                        <Select value={form.gender || ''} onValueChange={v => handleChange('gender', v)}>
                          <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                            <SelectValue placeholder="Genre" />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="Male">Homme</SelectItem>
                            <SelectItem value="Female">Femme</SelectItem>
                            <SelectItem value="Other">Autre</SelectItem>
                          </SelectContent>
                        </Select>
                      </div>
                      <div>
                        <Label htmlFor="birthLocation">Lieu de naissance</Label>
                        <input 
                          id="birthLocation" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.birthLocation || ''} 
                          onChange={e => handleChange('birthLocation', e.target.value)} 
                          placeholder="Lieu de naissance"
                        />
                      </div>
                      <div>
                        <Label htmlFor="birthDate">Date de naissance</Label>
                        <input 
                          id="birthDate" 
                          type="date" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.birthDate || ''} 
                          onChange={e => handleChange('birthDate', e.target.value)} 
                        />
                      </div>
                      <div>
                        <Label htmlFor="jobTitle">Titre du poste</Label>
                        <input 
                          id="jobTitle" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.jobTitle || ''} 
                          onChange={e => handleChange('jobTitle', e.target.value)} 
                          placeholder="Titre du poste"
                        />
                      </div>
                      <div>
                        <Label htmlFor="registrationNumber">Matricule</Label>
                        <input 
                          id="registrationNumber" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.registrationNumber || ''} 
                          onChange={e => handleChange('registrationNumber', e.target.value)} 
                          placeholder="Matricule"
                        />
                      </div>
                      <div>
                        <Label htmlFor="entryDateToCompany">Entré à l'entreprise le</Label>
                        <input 
                          id="entryDateToCompany" 
                          type="date" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form.entryDateToCompany || ''} 
                          onChange={e => handleChange('entryDateToCompany', e.target.value)} 
                        />
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Antecendents personnels */}
                <Collapsible open={openSections.personalHistory} onOpenChange={() => toggleSection('personalHistory')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Antecendents personnels</span>
                    {openSections.personalHistory ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div>
                        <Label htmlFor="congenitalDisorders">Affection congénitales</Label>
                        <textarea 
                          id="congenitalDisorders" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.congenitalDisorders || ''} 
                          onChange={e => handleChange('congenitalDisorders', e.target.value)} 
                          placeholder="Affection congénitales"
                        />
                      </div>
                      <div>
                        <Label htmlFor="diseases">Maladies</Label>
                        <textarea 
                          id="diseases" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.diseases || ''} 
                          onChange={e => handleChange('diseases', e.target.value)} 
                          placeholder="Maladies"
                        />
                      </div>
                      <div>
                        <Label htmlFor="surgicalInterventions">Interventions chirurgicales</Label>
                        <textarea 
                          id="surgicalInterventions" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.surgicalInterventions || ''} 
                          onChange={e => handleChange('surgicalInterventions', e.target.value)} 
                          placeholder="Interventions chirurgicales"
                        />
                      </div>
                      <div>
                        <Label htmlFor="workAccidents">Accidents du travail</Label>
                        <textarea 
                          id="workAccidents" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.workAccidents || ''} 
                          onChange={e => handleChange('workAccidents', e.target.value)} 
                          placeholder="Accidents du travail"
                        />
                      </div>
                      <div>
                        <Label htmlFor="otherAccidents">Autres accidents</Label>
                        <textarea 
                          id="otherAccidents" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.otherAccidents || ''} 
                          onChange={e => handleChange('otherAccidents', e.target.value)} 
                          placeholder="Autres accidents"
                        />
                      </div>
                      <div>
                        <Label htmlFor="nonCompensableOccupationalDiseases">Maladies professionnelles non indemnisables</Label>
                        <textarea 
                          id="nonCompensableOccupationalDiseases" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.nonCompensableOccupationalDiseases || ''} 
                          onChange={e => handleChange('nonCompensableOccupationalDiseases', e.target.value)} 
                          placeholder="Maladies professionnelles non indemnisables"
                        />
                      </div>
                      <div>
                        <Label htmlFor="compensableOccupationalDiseases">Maladies professionnelles indemnisables</Label>
                        <textarea 
                          id="compensableOccupationalDiseases" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.compensableOccupationalDiseases || ''} 
                          onChange={e => handleChange('compensableOccupationalDiseases', e.target.value)} 
                          placeholder="Maladies professionnelles indemnisables"
                        />
                      </div>
                      <div>
                        <Label htmlFor="poisoningOtherThanOccupationalPoisonings">Intoxications (hors professionnelles)</Label>
                        <textarea 
                          id="poisoningOtherThanOccupationalPoisonings" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.poisoningOtherThanOccupationalPoisonings || ''} 
                          onChange={e => handleChange('poisoningOtherThanOccupationalPoisonings', e.target.value)}
                          placeholder="Intoxications (hors professionnelles)"
                        />
                      </div>
                    </div>

                    {/* Vaccinations */}
                    <div className="space-y-4">
                      <div className="flex items-center justify-between">
                        <Label className="text-base font-semibold">Vaccinations</Label>
                        <Button
                          type="button"
                          onClick={() => handleChange('vaccinations', [...(form.vaccinations || []), { name: '', date: '', serumInjections: '', serumInjectionsDate: '' }])}
                          size="sm"
                          className="h-8 text-white"
                          style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                        >
                          <Plus className="h-4 w-4 mr-1" />
                          Ajouter vaccination
                        </Button>
                      </div>
                      {(form.vaccinations && form.vaccinations.length > 0) ? (
                        <div className="border rounded-lg overflow-hidden">
                          <Table>
                            <TableHeader>
                              <TableRow className="bg-slate-50 dark:bg-slate-800">
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Nom du vaccin</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Injections sérum</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date injections</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300 w-20">Actions</TableHead>
                              </TableRow>
                            </TableHeader>
                            <TableBody>
                              {form.vaccinations.map((vaccination: any, idx: number) => (
                                <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                  <TableCell className="p-2">
                                    <input
                                      placeholder="Nom du vaccin"
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vaccination.name || ''}
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vaccination, name: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <input
                                      type="date"
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vaccination.date ? vaccination.date.substring(0, 10) : ''}
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vaccination, date: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <input
                                      placeholder="Injections sérum"
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vaccination.serumInjections || ''}
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vaccination, serumInjections: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <input
                                      type="date"
                                      className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                      value={vaccination.serumInjectionsDate ? vaccination.serumInjectionsDate.substring(0, 10) : ''}
                                      onChange={e => {
                                        const updated = [...(form.vaccinations || [])];
                                        updated[idx] = { ...vaccination, serumInjectionsDate: e.target.value };
                                        handleChange('vaccinations', updated);
                                      }}
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <Button
                                      type="button"
                                      onClick={() => {
                                        const updated = (form.vaccinations || []).filter((_: any, i: number) => i !== idx);
                                        handleChange('vaccinations', updated);
                                      }}
                                      size="sm"
                                      variant="outline"
                                      className="h-8 w-8 p-0 border-red-200 dark:border-red-800 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20"
                                    >
                                      <Trash2 className="h-4 w-4" />
                                    </Button>
                                  </TableCell>
                                </TableRow>
                              ))}
                            </TableBody>
                          </Table>
                        </div>
                      ) : (
                        <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                          <div className="text-sm">Aucune vaccination enregistrée</div>
                          <div className="text-xs mt-1">Cliquez sur "Ajouter vaccination" pour commencer</div>
                        </div>
                      )}
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Work History */}
                <Collapsible open={openSections.workHistory} onOpenChange={() => toggleSection('workHistory')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Antécédents professionnels</span>
                    {openSections.workHistory ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-4">
                      <div className="flex items-center justify-between">
                        <Label className="text-base font-semibold">Expériences professionnelles</Label>
                        <Button
                          type="button"
                          onClick={() => handleChange('workHistory', [...(form?.workHistory || []), { company: '', jobTitle: '', entryDate: '', leavingDate: '' }])}
                          size="sm"
                          className="h-8 text-white"
                          style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                        >
                          <Plus className="h-4 w-4 mr-1" />
                          Ajouter expérience
                        </Button>
                      </div>
                      {(form?.workHistory && form.workHistory.length > 0) ? (
                        <div className="border rounded-lg overflow-hidden">
                          <Table>
                            <TableHeader>
                              <TableRow className="bg-slate-50 dark:bg-slate-800">
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Entreprise</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Poste</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date d'entrée</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date de sortie</TableHead>
                                <TableHead className="font-semibold text-slate-700 dark:text-slate-300 w-20">Actions</TableHead>
                              </TableRow>
                            </TableHeader>
                            <TableBody>
                              {form.workHistory.map((work: any, idx: number) => (
                                <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                  <TableCell className="p-2">
                                    <Input
                                      placeholder="Nom de l'entreprise"
                                      value={work.companyName || ''}
                                      onChange={e => {
                                        const updated = [...(form.workHistory || [])];
                                        updated[idx] = { ...work, companyName: e.target.value };
                                        handleChange('workHistory', updated);
                                      }}
                                      className="border-slate-200 dark:border-slate-700"
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <Input
                                      placeholder="Titre du poste"
                                      value={work.jobTitle || ''}
                                      onChange={e => {
                                        const updated = [...(form.workHistory || [])];
                                        updated[idx] = { ...work, jobTitle: e.target.value };
                                        handleChange('workHistory', updated);
                                      }}
                                      className="border-slate-200 dark:border-slate-700"
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <Input
                                      type="date"
                                      value={work.entryDate ? work.entryDate.substring(0, 10) : ''}
                                      onChange={e => {
                                        const updated = [...(form.workHistory || [])];
                                        updated[idx] = { ...work, entryDate: e.target.value };
                                        handleChange('workHistory', updated);
                                      }}
                                      className="border-slate-200 dark:border-slate-700"
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <Input
                                      type="date"
                                      value={work.leavingDate ? work.leavingDate.substring(0, 10) : ''}
                                      onChange={e => {
                                        const updated = [...(form.workHistory || [])];
                                        updated[idx] = { ...work, leavingDate: e.target.value };
                                        handleChange('workHistory', updated);
                                      }}
                                      className="border-slate-200 dark:border-slate-700"
                                    />
                                  </TableCell>
                                  <TableCell className="p-2">
                                    <Button
                                      type="button"
                                      onClick={() => {
                                        const updated = (form.workHistory || []).filter((_: any, i: number) => i !== idx);
                                        handleChange('workHistory', updated);
                                      }}
                                      size="sm"
                                      variant="outline"
                                      className="h-8 w-8 p-0 border-red-200 dark:border-red-800 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20"
                                    >
                                      <Trash2 className="h-4 w-4" />
                                    </Button>
                                  </TableCell>
                                </TableRow>
                              ))}
                            </TableBody>
                          </Table>
                        </div>
                      ) : (
                        <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                          <div className="text-sm">Aucune expérience professionnelle enregistrée</div>
                          <div className="text-xs mt-1">Cliquez sur "Ajouter expérience" pour commencer</div>
                        </div>
                      )}
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Antecédents herditaires et familiaux */}
                <Collapsible open={openSections.familyHistory} onOpenChange={() => toggleSection('familyHistory')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Antecédents herditaires et familiaux</span>
                    {openSections.familyHistory ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div>
                        <Label htmlFor="ascendantsHistory">Ascendants</Label>
                        <textarea 
                          id="ascendantsHistory" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.ascendantsHistory || ''} 
                          onChange={e => handleChange('ascendantsHistory', e.target.value)} 
                          placeholder="Ascendants"
                        />
                      </div>
                      <div>
                        <Label htmlFor="spouseHistory">Conjoint</Label>
                        <textarea 
                          id="spouseHistory" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.spouseHistory || ''} 
                          onChange={e => handleChange('spouseHistory', e.target.value)} 
                          placeholder="Conjoint"
                        />
                      </div>
                      <div>
                        <Label htmlFor="childrenHistory">Enfants</Label>
                        <textarea 
                          id="childrenHistory" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.childrenHistory || ''} 
                          onChange={e => handleChange('childrenHistory', e.target.value)} 
                          placeholder="Enfants"
                        />
                      </div>
                      <div>
                        <Label htmlFor="collateralsHistory">Collatéraux</Label>
                        <textarea 
                          id="collateralsHistory" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                          value={form.collateralsHistory || ''} 
                          onChange={e => handleChange('collateralsHistory', e.target.value)} 
                          placeholder="Collatéraux"
                        />
                      </div>
                    </div>
                    <div className="mt-4">
                      <Label htmlFor="familyHistoryNote">Note</Label>
                      <textarea 
                        id="familyHistoryNote" 
                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                        value={form.familyHistoryNote || ''} 
                        onChange={e => handleChange('familyHistoryNote', e.target.value)} 
                        placeholder="Note"
                      />
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Examens medicaux */}
                <Collapsible open={openSections.medicalExams} onOpenChange={() => toggleSection('medicalExams')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Examens medicaux</span>
                    {openSections.medicalExams ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-4">
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                          <Label htmlFor="medicalExaminationDate">Date d'examen médical</Label>
                          <input 
                            id="medicalExaminationDate" 
                            type="date" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.medicalExaminationDate || ''} 
                            onChange={e => handleChange('medicalExaminationDate', e.target.value)} 
                          />
                        </div>
                        <div>
                          <Label htmlFor="doctor">Médecin</Label>
                          <input 
                            id="doctor" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.doctor || ''} 
                            onChange={e => handleChange('doctor', e.target.value)} 
                            placeholder="Médecin"
                          />
                        </div>
                        <div>
                          <Label htmlFor="teeth">Dents</Label>
                          <input 
                            id="teeth" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.teeth || ''} 
                            onChange={e => handleChange('teeth', e.target.value)} 
                            placeholder="Dents"
                          />
                        </div>
                        <div>
                          <Label htmlFor="integuments">Téguments</Label>
                          <input 
                            id="integuments" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.integuments || ''} 
                            onChange={e => handleChange('integuments', e.target.value)} 
                            placeholder="Téguments"
                          />
                        </div>
                        <div>
                          <Label htmlFor="height">Taille (cm)</Label>
                          <input 
                            id="height" 
                            type="number" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={(form.height as any) || ''} 
                            onChange={e => handleChange('height', e.target.value)} 
                            placeholder="Taille (cm)"
                          />
                        </div>
                        <div>
                          <Label htmlFor="weight">Poids (kg)</Label>
                          <input 
                            id="weight" 
                            type="number" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={(form.weight as any) || ''} 
                            onChange={e => handleChange('weight', e.target.value)} 
                            placeholder="Poids (kg)"
                          />
                        </div>
                      </div>

                      {/* Vision Tests */}
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                          <Label htmlFor="leftEyeFarVision">Vision de loin - Œil gauche</Label>
                          <input 
                            id="leftEyeFarVision" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.leftEyeFarVision || ''} 
                            onChange={e => handleChange('leftEyeFarVision', e.target.value)} 
                            placeholder="Vision de loin - Œil gauche"
                          />
                        </div>
                        <div>
                          <Label htmlFor="rightEyeFarVision">Vision de loin - Œil droit</Label>
                          <input 
                            id="rightEyeFarVision" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.rightEyeFarVision || ''} 
                            onChange={e => handleChange('rightEyeFarVision', e.target.value)} 
                            placeholder="Vision de loin - Œil droit"
                          />
                        </div>
                        <div>
                          <Label htmlFor="leftEyeNearVision">Vision de près - Œil gauche</Label>
                          <input 
                            id="leftEyeNearVision" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.leftEyeNearVision || ''} 
                            onChange={e => handleChange('leftEyeNearVision', e.target.value)} 
                            placeholder="Vision de près - Œil gauche"
                          />
                        </div>
                        <div>
                          <Label htmlFor="rightEyeNearVision">Vision de près - Œil droit</Label>
                          <input 
                            id="rightEyeNearVision" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.rightEyeNearVision || ''} 
                            onChange={e => handleChange('rightEyeNearVision', e.target.value)} 
                            placeholder="Vision de près - Œil droit"
                          />
                        </div>

                        {/* Hearing Tests */}
                        <div>
                          <Label htmlFor="leftEarHearing">Audition - Oreille gauche</Label>
                          <input 
                            id="leftEarHearing" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.leftEarHearing || ''} 
                            onChange={e => handleChange('leftEarHearing', e.target.value)} 
                            placeholder="Audition - Oreille gauche"
                          />
                        </div>
                        <div>
                          <Label htmlFor="rightEarHearing">Audition - Oreille droite</Label>
                          <input 
                            id="rightEarHearing" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form.rightEarHearing || ''} 
                            onChange={e => handleChange('rightEarHearing', e.target.value)} 
                            placeholder="Audition - Oreille droite"
                          />
                        </div>
                      </div>

                      {/* Blood Type */}
                      <div className="grid grid-cols-2 gap-4">
                        <div>
                          <Label>Groupe sanguin</Label>
                          <Select value={form.bloodType || ''} onValueChange={v => handleChange('bloodType', v)}>
                            <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                              <SelectValue placeholder="Type" />
                            </SelectTrigger>
                            <SelectContent>
                              <SelectItem value="A">A</SelectItem>
                              <SelectItem value="B">B</SelectItem>
                              <SelectItem value="AB">AB</SelectItem>
                              <SelectItem value="O">O</SelectItem>
                            </SelectContent>
                          </Select>
                        </div>
                        <div>
                          <Label>Rhésus</Label>
                          <Select value={form.bloodSign || ''} onValueChange={v => handleChange('bloodSign', v)}>
                            <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                              <SelectValue placeholder="Rhésus" />
                            </SelectTrigger>
                            <SelectContent>
                              <SelectItem value="+">+</SelectItem>
                              <SelectItem value="-">-</SelectItem>
                            </SelectContent>
                          </Select>
                        </div>
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Examens radiologique */}
                <Collapsible open={openSections.radiologicalExams} onOpenChange={() => toggleSection('radiologicalExams')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Examens radiologique</span>
                    {openSections.radiologicalExams ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-4">
                      {/* Physical examination fields for radiological section */}
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                          <Label htmlFor="musculoskeletalSystem">Appareil locomoteur</Label>
                          <input 
                            id="musculoskeletalSystem" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.musculoskeletalSystem || ''} 
                            onChange={e => handleChange('musculoskeletalSystem', e.target.value)} 
                            placeholder="Appareil locomoteur"
                          />
                        </div>
                      </div>

                      {/* Respiratory System */}
                      <div className="space-y-2">
                        <Label>Appareil respiratoire</Label>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="respiratorySystem_rhino">Rhino</Label>
                            <input 
                              id="respiratorySystem_rhino" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.respiratorySystem?.rhino || ''} 
                              onChange={e => handleChange('respiratorySystem.rhino', e.target.value)} 
                              placeholder="Rhino"
                            />
                          </div>
                          <div>
                            <Label htmlFor="respiratorySystem_pharynx">Pharynx</Label>
                            <input 
                              id="respiratorySystem_pharynx" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.respiratorySystem?.pharynx || ''} 
                              onChange={e => handleChange('respiratorySystem.pharynx', e.target.value)} 
                              placeholder="Pharynx"
                            />
                          </div>
                          <div>
                            <Label htmlFor="respiratorySystem_lungs">Poumons</Label>
                            <input 
                              id="respiratorySystem_lungs" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.respiratorySystem?.lungs || ''} 
                              onChange={e => handleChange('respiratorySystem.lungs', e.target.value)} 
                              placeholder="Poumons"
                            />
                          </div>
                          <div>
                            <Label htmlFor="respiratorySystem_pleura">Plèvre</Label>
                            <input 
                              id="respiratorySystem_pleura" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.respiratorySystem?.pleura || ''} 
                              onChange={e => handleChange('respiratorySystem.pleura', e.target.value)} 
                              placeholder="Plèvre"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Circulatory System */}
                      <div className="space-y-2">
                        <Label>Appareil circulatoire</Label>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="circulatorySystem_heartAndVessels">Cœur et vaisseaux</Label>
                            <input 
                              id="circulatorySystem_heartAndVessels" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.circulatorySystem?.heartAndVessels || ''} 
                              onChange={e => handleChange('circulatorySystem.heartAndVessels', e.target.value)} 
                              placeholder="Cœur et vaisseaux"
                            />
                          </div>
                          <div>
                            <Label htmlFor="circulatorySystem_pulse">Pouls</Label>
                            <input 
                              id="circulatorySystem_pulse" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.circulatorySystem?.pulse || ''} 
                              onChange={e => handleChange('circulatorySystem.pulse', e.target.value)} 
                              placeholder="Pouls"
                            />
                          </div>
                          <div>
                            <Label htmlFor="circulatorySystem_bloodPressure">Tension artérielle</Label>
                            <input 
                              id="circulatorySystem_bloodPressure" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.circulatorySystem?.bloodPressure || ''} 
                              onChange={e => handleChange('circulatorySystem.bloodPressure', e.target.value)} 
                              placeholder="Tension artérielle"
                            />
                          </div>
                          <div>
                            <Label htmlFor="circulatorySystem_varicoseVeins">Varices</Label>
                            <input 
                              id="circulatorySystem_varicoseVeins" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.circulatorySystem?.varicoseVeins || ''} 
                              onChange={e => handleChange('circulatorySystem.varicoseVeins', e.target.value)} 
                              placeholder="Varices"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Abdomen Details */}
                      <div className="space-y-2">
                        <Label>Abdomen</Label>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="abdomenDetails_stomach">Estomac</Label>
                            <input 
                              id="abdomenDetails_stomach" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.abdomenDetails?.stomach || ''} 
                              onChange={e => handleChange('abdomenDetails.stomach', e.target.value)} 
                              placeholder="Estomac"
                            />
                          </div>
                          <div>
                            <Label htmlFor="abdomenDetails_intestines">Intestins</Label>
                            <input 
                              id="abdomenDetails_intestines" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.abdomenDetails?.intestines || ''} 
                              onChange={e => handleChange('abdomenDetails.intestines', e.target.value)} 
                              placeholder="Intestins"
                            />
                          </div>
                          <div>
                            <Label htmlFor="abdomenDetails_liver">Foie</Label>
                            <input 
                              id="abdomenDetails_liver" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.abdomenDetails?.liver || ''} 
                              onChange={e => handleChange('abdomenDetails.liver', e.target.value)} 
                              placeholder="Foie"
                            />
                          </div>
                          <div>
                            <Label htmlFor="abdomenDetails_walls">Parois</Label>
                            <input 
                              id="abdomenDetails_walls" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.abdomenDetails?.walls || ''} 
                              onChange={e => handleChange('abdomenDetails.walls', e.target.value)} 
                              placeholder="Parois"
                            />
                          </div>
                          <div>
                            <Label htmlFor="abdomenDetails_hernias">Hernies</Label>
                            <input 
                              id="abdomenDetails_hernias" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.abdomenDetails?.hernias || ''} 
                              onChange={e => handleChange('abdomenDetails.hernias', e.target.value)} 
                              placeholder="Hernies"
                            />
                          </div>
                          <div>
                            <Label htmlFor="abdomenDetails_ptosis">Ptosis</Label>
                            <input 
                              id="abdomenDetails_ptosis" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.abdomenDetails?.ptosis || ''} 
                              onChange={e => handleChange('abdomenDetails.ptosis', e.target.value)} 
                              placeholder="Ptosis"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Genitourinary System */}
                      <div className="space-y-2">
                        <Label>Appareil génito-urinaire</Label>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="genitourinarySystemDetails_urinary">Urinaire</Label>
                            <input 
                              id="genitourinarySystemDetails_urinary" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.genitourinarySystemDetails?.urinary || ''} 
                              onChange={e => handleChange('genitourinarySystemDetails.urinary', e.target.value)} 
                              placeholder="Urinaire"
                            />
                          </div>
                          <div>
                            <Label htmlFor="genitourinarySystemDetails_genital">Génital</Label>
                            <input 
                              id="genitourinarySystemDetails_genital" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.genitourinarySystemDetails?.genital || ''} 
                              onChange={e => handleChange('genitourinarySystemDetails.genital', e.target.value)} 
                              placeholder="Génital"
                            />
                          </div>
                          <div>
                            <Label htmlFor="genitourinarySystemDetails_albumin">Albumine</Label>
                            <input 
                              id="genitourinarySystemDetails_albumin" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.genitourinarySystemDetails?.albumin || ''} 
                              onChange={e => handleChange('genitourinarySystemDetails.albumin', e.target.value)} 
                              placeholder="Albumine"
                            />
                          </div>
                          <div>
                            <Label htmlFor="genitourinarySystemDetails_sugar">Sucre</Label>
                            <input 
                              id="genitourinarySystemDetails_sugar" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.genitourinarySystemDetails?.sugar || ''} 
                              onChange={e => handleChange('genitourinarySystemDetails.sugar', e.target.value)} 
                              placeholder="Sucre"
                            />
                          </div>
                          <div>
                            <Label htmlFor="genitourinarySystemDetails_period">Période</Label>
                            <input 
                              id="genitourinarySystemDetails_period" 
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.genitourinarySystemDetails?.period || ''} 
                              onChange={e => handleChange('genitourinarySystemDetails.period', e.target.value)} 
                              placeholder="Période"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Other system fields */}
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                          <Label htmlFor="spleen">Rate</Label>
                          <input 
                            id="spleen" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.spleen || ''} 
                            onChange={e => handleChange('spleen', e.target.value)} 
                            placeholder="Rate"
                          />
                        </div>
                        <div>
                          <Label htmlFor="lymphNodes">Ganglions lymphatiques</Label>
                          <input 
                            id="lymphNodes" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.lymphNodes || ''} 
                            onChange={e => handleChange('lymphNodes', e.target.value)} 
                            placeholder="Ganglions lymphatiques"
                          />
                        </div>
                        <div>
                          <Label htmlFor="endocrinesGlands">Glandes endocrines</Label>
                          <input 
                            id="endocrinesGlands" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.endocrinesGlands || ''} 
                            onChange={e => handleChange('endocrinesGlands', e.target.value)} 
                            placeholder="Glandes endocrines"
                          />
                        </div>
                        <div>
                          <Label htmlFor="neuropsyche">Neuropsyche</Label>
                          <input 
                            id="neuropsyche" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.neuropsyche || ''} 
                            onChange={e => handleChange('neuropsyche', e.target.value)} 
                            placeholder="Neuropsyche"
                          />
                        </div>
                        <div>
                          <Label htmlFor="tremor">Tremblement</Label>
                          <input 
                            id="tremor" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.tremor || ''} 
                            onChange={e => handleChange('tremor', e.target.value)} 
                            placeholder="Tremblement"
                          />
                        </div>
                        <div>
                          <Label htmlFor="balance">Équilibre</Label>
                          <input 
                            id="balance" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.balance || ''} 
                            onChange={e => handleChange('balance', e.target.value)} 
                            placeholder="Équilibre"
                          />
                        </div>
                        <div>
                          <Label htmlFor="tendons">Tendons</Label>
                          <input 
                            id="tendons" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.tendons || ''} 
                            onChange={e => handleChange('tendons', e.target.value)} 
                            placeholder="Tendons"
                          />
                        </div>
                        <div>
                          <Label htmlFor="eyepieces">Oculaires</Label>
                          <input 
                            id="eyepieces" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.eyepieces || ''} 
                            onChange={e => handleChange('eyepieces', e.target.value)} 
                            placeholder="Oculaires"
                          />
                        </div>
                        <div>
                          <Label htmlFor="contagiousDiseases">Maladies contagieuses</Label>
                          <input 
                            id="contagiousDiseases" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.contagiousDiseases || ''} 
                            onChange={e => handleChange('contagiousDiseases', e.target.value)} 
                            placeholder="Maladies contagieuses"
                          />
                        </div>
                        <div>
                          <Label htmlFor="serologicalReactions">Réactions sérologiques</Label>
                          <input 
                            id="serologicalReactions" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.serologicalReactions || ''} 
                            onChange={e => handleChange('serologicalReactions', e.target.value)} 
                            placeholder="Réactions sérologiques"
                          />
                        </div>
                      </div>

                      {/* Special Examinations */}
                      <div className="space-y-4">
                        <div className="flex items-center justify-between">
                          <Label className="text-base font-semibold">Examens spéciaux</Label>
                          <Button
                            type="button"
                            onClick={() => handleChange('specialExaminations', [...(form?.specialExaminations || []), { type: '', date: '', result: '' }])}
                            size="sm"
                            className="h-8 text-white"
                            style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                          >
                            <Plus className="h-4 w-4 mr-1" />
                            Ajouter examen
                          </Button>
                        </div>
                        {(form?.specialExaminations && form.specialExaminations.length > 0) ? (
                          <div className="border rounded-lg overflow-hidden">
                            <Table>
                              <TableHeader>
                                <TableRow className="bg-slate-50 dark:bg-slate-800">
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Type d'examen</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Résultat</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300 w-20">Actions</TableHead>
                                </TableRow>
                              </TableHeader>
                              <TableBody>
                                {form.specialExaminations.map((exam: any, idx: number) => (
                                  <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                    <TableCell className="p-2">
                                      <Input
                                        placeholder="Type d'examen"
                                        value={exam.type || ''}
                                        onChange={e => {
                                          const updated = [...(form.specialExaminations || [])];
                                          updated[idx] = { ...exam, type: e.target.value };
                                          handleChange('specialExaminations', updated);
                                        }}
                                        className="border-slate-200 dark:border-slate-700"
                                      />
                                    </TableCell>
                                    <TableCell className="p-2">
                                      <Input
                                        type="date"
                                        value={exam.date ? exam.date.substring(0, 10) : ''}
                                        onChange={e => {
                                          const updated = [...(form.specialExaminations || [])];
                                          updated[idx] = { ...exam, date: e.target.value };
                                          handleChange('specialExaminations', updated);
                                        }}
                                        className="border-slate-200 dark:border-slate-700"
                                      />
                                    </TableCell>
                                    <TableCell className="p-2">
                                      <Input
                                        placeholder="Résultat"
                                        value={exam.result || ''}
                                        onChange={e => {
                                          const updated = [...(form.specialExaminations || [])];
                                          updated[idx] = { ...exam, result: e.target.value };
                                          handleChange('specialExaminations', updated);
                                        }}
                                        className="border-slate-200 dark:border-slate-700"
                                      />
                                    </TableCell>
                                    <TableCell className="p-2">
                                      <Button
                                        type="button"
                                        onClick={() => {
                                          const updated = (form.specialExaminations || []).filter((_: any, i: number) => i !== idx);
                                          handleChange('specialExaminations', updated);
                                        }}
                                        size="sm"
                                        variant="outline"
                                        className="h-8 w-8 p-0 border-red-200 dark:border-red-800 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20"
                                      >
                                        <Trash2 className="h-4 w-4" />
                                      </Button>
                                    </TableCell>
                                  </TableRow>
                                ))}
                              </TableBody>
                            </Table>
                          </div>
                        ) : (
                          <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                            <div className="text-sm">Aucun examen spécial enregistré</div>
                            <div className="text-xs mt-1">Cliquez sur "Ajouter examen" pour commencer</div>
                          </div>
                        )}
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>

                
                {/* Plan Médicale */}
                <Collapsible open={openSections.medicalPlan} onOpenChange={() => toggleSection('medicalPlan')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Plan Médicale</span>
                    {openSections.medicalPlan ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                        <div>
                          <Label htmlFor="subjectPresenting">Sujet présentant</Label>
                          <input 
                            id="subjectPresenting" 
                            className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                            value={form?.subjectPresenting || ''} 
                            onChange={e => handleChange('subjectPresenting', e.target.value)} 
                            placeholder="Sujet présentant"
                          />
                        </div>
                  </CollapsibleContent>
                </Collapsible>

                {/* Conclusion medicales */}
                <Collapsible open={openSections.medicalConclusions} onOpenChange={() => toggleSection('medicalConclusions')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Conclusion medicales</span>
                    {openSections.medicalConclusions ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="grid grid-cols-1 gap-4">
                      <div>
                        <Label>Aptitude au travail</Label>
                        <Select value={form?.workAbility || ''} onValueChange={v => handleChange('workAbility', v)}>
                          <SelectTrigger className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100">
                            <SelectValue placeholder="Aptitude au travail" />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="Apte">Apte</SelectItem>
                            <SelectItem value="Inapte">Inapte</SelectItem>
                            <SelectItem value="Apte avec restrictions">Apte avec restrictions</SelectItem>
                            <SelectItem value="Apte temporairement">Apte temporairement</SelectItem>
                          </SelectContent>
                        </Select>
                      </div>
                      <div>
                        <Label htmlFor="medicalConclusions">Conclusions médicales</Label>
                        <textarea 
                          id="medicalConclusions" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[120px]"
                          value={form?.medicalConclusions || ''} 
                          onChange={e => handleChange('medicalConclusions', e.target.value)} 
                          placeholder="Conclusions médicales"
                        />
                      </div>
                      {/* Radiological examination */}
                      <div>
                        <Label htmlFor="radiologicalExamination">Examen radiologique</Label>
                        <input 
                          id="radiologicalExamination" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                          value={form?.radiologicalExamination || ''} 
                          onChange={e => handleChange('radiologicalExamination', e.target.value)} 
                          placeholder="Examen radiologique"
                        />
                      </div>
                        <div>
                        <Label htmlFor="doctorObservations">Observations du médecin</Label>
                        <textarea 
                          id="doctorObservations" 
                          className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[120px]"
                          value={form?.doctorObservations || ''} 
                          onChange={e => handleChange('doctorObservations', e.target.value)} 
                          placeholder="Observations du médecin"
                        />
                    </div>
                      
                    </div>
                    
                  </CollapsibleContent>
                </Collapsible>


                        
                {/* Fiche de poste */}
                <Collapsible open={openSections.workRecord} onOpenChange={() => toggleSection('workRecord')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Fiche de travail</span>
                    {openSections.workRecord ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-6">
                      {/* Biométrie */}
                      <div className="space-y-4">
                        <h3 className="text-md font-semibold text-slate-800 dark:text-slate-200">Biométrie</h3>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="workRecord_biometry_height">Taille (cm)</Label>
                            <input 
                              id="workRecord_biometry_height"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.biometry?.height || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  biometry: {
                                    ...form?.workRecord?.biometry,
                                    height: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Taille (cm)"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_biometry_chestCircumference">Périmètre thoracique (cm)</Label>
                            <input 
                              id="workRecord_biometry_chestCircumference"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.biometry?.chestCircumference || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  biometry: {
                                    ...form?.workRecord?.biometry,
                                    chestCircumference: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Périmètre thoracique (cm)"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_biometry_weight">Poids (kg)</Label>
                            <input 
                              id="workRecord_biometry_weight"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.biometry?.weight || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  biometry: {
                                    ...form?.workRecord?.biometry,
                                    weight: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Poids (kg)"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Organes des sens */}
                      <div className="space-y-4">
                        <h3 className="text-md font-semibold text-slate-800 dark:text-slate-200">Organes des sens</h3>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_vision_near">Vision de près</Label>
                            <input 
                              id="workRecord_sensoryOrgans_vision_near"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.vision?.near || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    vision: {
                                      ...form?.workRecord?.sensoryOrgans?.vision,
                                      near: e.target.value
                                    }
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Vision de près"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_vision_far">Vision de loin</Label>
                            <input 
                              id="workRecord_sensoryOrgans_vision_far"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.vision?.far || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    vision: {
                                      ...form?.workRecord?.sensoryOrgans?.vision,
                                      far: e.target.value
                                    }
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Vision de loin"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_vision_colors">Vision des couleurs</Label>
                            <input 
                              id="workRecord_sensoryOrgans_vision_colors"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.vision?.colors || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    vision: {
                                      ...form?.workRecord?.sensoryOrgans?.vision,
                                      colors: e.target.value
                                    }
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Vision des couleurs"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_hearing">Audition</Label>
                            <input 
                              id="workRecord_sensoryOrgans_hearing"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.hearing || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    hearing: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Audition"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_balance">Équilibre</Label>
                            <input 
                              id="workRecord_sensoryOrgans_balance"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.balance || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    balance: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Équilibre"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_abilityToStand">Station debout</Label>
                            <input 
                              id="workRecord_sensoryOrgans_abilityToStand"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.abilityToStand || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    abilityToStand: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Station debout"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_movementsTrunk">Mouvements - Tronc</Label>
                            <input 
                              id="workRecord_sensoryOrgans_movementsTrunk"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.movementsTrunk || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    movementsTrunk: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Mouvements - Tronc"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_movementsPelvis">Mouvements - Bassin</Label>
                            <input 
                              id="workRecord_sensoryOrgans_movementsPelvis"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.movementsPelvis || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    movementsPelvis: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Mouvements - Bassin"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_muscularStrengthTrunk">Valeur musculaire - Tronc</Label>
                            <input 
                              id="workRecord_sensoryOrgans_muscularStrengthTrunk"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.muscularStrengthTrunk || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    muscularStrengthTrunk: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Valeur musculaire - Tronc"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_sensoryOrgans_muscularStrengthPelvis">Valeur musculaire - Bassin</Label>
                            <input 
                              id="workRecord_sensoryOrgans_muscularStrengthPelvis"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.sensoryOrgans?.muscularStrengthPelvis || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  sensoryOrgans: {
                                    ...form?.workRecord?.sensoryOrgans,
                                    muscularStrengthPelvis: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Valeur musculaire - Bassin"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Tolérance aux agents */}
                      <div className="space-y-4">
                        <h3 className="text-md font-semibold text-slate-800 dark:text-slate-200">Tolérance aux agents</h3>
                        <div className="grid grid-cols-1 gap-4">
                          <div>
                            <Label htmlFor="workRecord_toleranceToAgents_mechanical">Mécaniques (Trépidation)</Label>
                            <textarea 
                              id="workRecord_toleranceToAgents_mechanical"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.toleranceToAgents?.mechanical || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  toleranceToAgents: {
                                    ...form?.workRecord?.toleranceToAgents,
                                    mechanical: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Mécaniques (Trépidation)"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_toleranceToAgents_physicalTolerance">Physique (Intempérance)</Label>
                            <textarea 
                              id="workRecord_toleranceToAgents_physicalTolerance"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.toleranceToAgents?.physicalTolerance || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  toleranceToAgents: {
                                    ...form?.workRecord?.toleranceToAgents,
                                    physicalTolerance: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Physique (Intempérance)"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_toleranceToAgents_physicalIntolerance">Physique (Tempérance)</Label>
                            <textarea 
                              id="workRecord_toleranceToAgents_physicalIntolerance"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.toleranceToAgents?.physicalIntolerance || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  toleranceToAgents: {
                                    ...form?.workRecord?.toleranceToAgents,
                                    physicalIntolerance: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Physique (Tempérance)"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_toleranceToAgents_chemicalSkinIrritants">Chimiques - Irritants téguments</Label>
                            <textarea 
                              id="workRecord_toleranceToAgents_chemicalSkinIrritants"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.toleranceToAgents?.chemicalSkinIrritants || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  toleranceToAgents: {
                                    ...form?.workRecord?.toleranceToAgents,
                                    chemicalSkinIrritants: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Chimiques - Irritants téguments"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_toleranceToAgents_chemicalRespiratoryIrritants">Chimiques - Irritants respiratoires</Label>
                            <textarea 
                              id="workRecord_toleranceToAgents_chemicalRespiratoryIrritants"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.toleranceToAgents?.chemicalRespiratoryIrritants || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  toleranceToAgents: {
                                    ...form?.workRecord?.toleranceToAgents,
                                    chemicalRespiratoryIrritants: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Chimiques - Irritants respiratoires"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_toleranceToAgents_chemicalToxicAgents">Chimiques - Agents toxiques</Label>
                            <textarea 
                              id="workRecord_toleranceToAgents_chemicalToxicAgents"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.toleranceToAgents?.chemicalToxicAgents || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  toleranceToAgents: {
                                    ...form?.workRecord?.toleranceToAgents,
                                    chemicalToxicAgents: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Chimiques - Agents toxiques"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Conditions de travail */}
                      <div className="space-y-4">
                        <h3 className="text-md font-semibold text-slate-800 dark:text-slate-200">Conditions de travail</h3>
                        <div className="grid grid-cols-1 gap-4">
                          <div>
                            <Label htmlFor="workRecord_workConditions_workingHours">Horaires de travail</Label>
                            <input 
                              id="workRecord_workConditions_workingHours"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.workConditions?.workingHours || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  workConditions: {
                                    ...form?.workRecord?.workConditions,
                                    workingHours: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Horaires de travail"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_workConditions_travelRequirements">Déplacements</Label>
                            <input 
                              id="workRecord_workConditions_travelRequirements"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.workConditions?.travelRequirements || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  workConditions: {
                                    ...form?.workRecord?.workConditions,
                                    travelRequirements: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Déplacements"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_workConditions_generalAssessment">Bilan générale</Label>
                            <textarea 
                              id="workRecord_workConditions_generalAssessment"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.workConditions?.generalAssessment || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  workConditions: {
                                    ...form?.workRecord?.workConditions,
                                    generalAssessment: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Bilan générale"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_workConditions_conclusion">Conclusion</Label>
                            <textarea 
                              id="workRecord_workConditions_conclusion"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 min-h-[80px]"
                              value={form?.workRecord?.workConditions?.conclusion || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  workConditions: {
                                    ...form?.workRecord?.workConditions,
                                    conclusion: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Conclusion"
                            />
                          </div>
                        </div>
                      </div>

                      {/* Psychotechnique */}
                      <div className="space-y-4">
                        <h3 className="text-md font-semibold text-slate-800 dark:text-slate-200">Psychotechnique</h3>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_fatigueOutsideWork">Coefficient de fatigue hors travail</Label>
                            <input 
                              id="workRecord_psychotechnical_fatigueOutsideWork"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.fatigueOutsideWork || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    fatigueOutsideWork: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Coefficient de fatigue hors travail"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_educationLevel">Niveau scolaire</Label>
                            <input 
                              id="workRecord_psychotechnical_educationLevel"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.educationLevel || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    educationLevel: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Niveau scolaire"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_apprenticeship">Apprentissage</Label>
                            <input 
                              id="workRecord_psychotechnical_apprenticeship"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.apprenticeship || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    apprenticeship: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Apprentissage"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_certificateCAP">Certificat CAP</Label>
                            <input 
                              id="workRecord_psychotechnical_certificateCAP"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.certificateCAP || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    certificateCAP: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Certificat CAP"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_personalInterests">Goût du sujet</Label>
                            <input 
                              id="workRecord_psychotechnical_personalInterests"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.personalInterests || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    personalInterests: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Goût du sujet"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_monotonousWorkTolerance">Travail monotone</Label>
                            <input 
                              id="workRecord_psychotechnical_monotonousWorkTolerance"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.monotonousWorkTolerance || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    monotonousWorkTolerance: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Travail monotone"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_attentionWork">Travail avec attention</Label>
                            <input 
                              id="workRecord_psychotechnical_attentionWork"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.attentionWork || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    attentionWork: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Travail avec attention"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_machineWork">Travail sur machine</Label>
                            <input 
                              id="workRecord_psychotechnical_machineWork"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.machineWork || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    machineWork: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Travail sur machine"
                            />
                          </div>
                        </div>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_responsibilityAcceptance">Goût des responsabilités</Label>
                            <input 
                              id="workRecord_psychotechnical_responsibilityAcceptance"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.responsibilityAcceptance || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    responsibilityAcceptance: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Goût des responsabilités"
                            />
                          </div>
                          <div>
                            <Label htmlFor="workRecord_psychotechnical_technicalImprovementDesire">Désir perfectionnement technique</Label>
                            <input 
                              id="workRecord_psychotechnical_technicalImprovementDesire"
                              className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                              value={form?.workRecord?.psychotechnical?.technicalImprovementDesire || ''} 
                              onChange={e => {
                                const newWorkRecord = {
                                  ...form?.workRecord,
                                  psychotechnical: {
                                    ...form?.workRecord?.psychotechnical,
                                    technicalImprovementDesire: e.target.value
                                  }
                                };
                                handleChange('workRecord', newWorkRecord);
                              }}
                              placeholder="Désir perfectionnement technique"
                            />
                          </div>
                        </div>

                        <div className="space-y-4">
                          <h4 className="text-sm font-semibold text-slate-700 dark:text-slate-300">Examen psychotechnique</h4>
                          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                            <div>
                              <Label htmlFor="workRecord_psychotechnical_psychotechnicalExam_date">Date</Label>
                              <input 
                                id="workRecord_psychotechnical_psychotechnicalExam_date"
                                type="date"
                                className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                value={form?.workRecord?.psychotechnical?.psychotechnicalExam?.date || ''} 
                                onChange={e => {
                                  const newWorkRecord = {
                                    ...form?.workRecord,
                                    psychotechnical: {
                                      ...form?.workRecord?.psychotechnical,
                                      psychotechnicalExam: {
                                        ...form?.workRecord?.psychotechnical?.psychotechnicalExam,
                                        date: e.target.value
                                      }
                                    }
                                  };
                                  handleChange('workRecord', newWorkRecord);
                                }}
                              />
                            </div>
                            <div>
                              <Label htmlFor="workRecord_psychotechnical_psychotechnicalExam_location">Lieu</Label>
                              <input 
                                id="workRecord_psychotechnical_psychotechnicalExam_location"
                                className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                value={form?.workRecord?.psychotechnical?.psychotechnicalExam?.location || ''} 
                                onChange={e => {
                                  const newWorkRecord = {
                                    ...form?.workRecord,
                                    psychotechnical: {
                                      ...form?.workRecord?.psychotechnical,
                                      psychotechnicalExam: {
                                        ...form?.workRecord?.psychotechnical?.psychotechnicalExam,
                                        location: e.target.value
                                      }
                                    }
                                  };
                                  handleChange('workRecord', newWorkRecord);
                                }}
                                placeholder="Lieu"
                              />
                            </div>
                            <div>
                              <Label htmlFor="workRecord_psychotechnical_psychotechnicalExam_examNumber">Numéro d'examen</Label>
                              <input 
                                id="workRecord_psychotechnical_psychotechnicalExam_examNumber"
                                className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                value={form?.workRecord?.psychotechnical?.psychotechnicalExam?.examNumber || ''} 
                                onChange={e => {
                                  const newWorkRecord = {
                                    ...form?.workRecord,
                                    psychotechnical: {
                                      ...form?.workRecord?.psychotechnical,
                                      psychotechnicalExam: {
                                        ...form?.workRecord?.psychotechnical?.psychotechnicalExam,
                                        examNumber: e.target.value
                                      }
                                    }
                                  };
                                  handleChange('workRecord', newWorkRecord);
                                }}
                                placeholder="Numéro d'examen"
                              />
                            </div>
                          </div>
                        </div>
                      </div>

                      {/* Historique des postes */}
                      <div className="space-y-4">
                        <div className="flex items-center justify-between">
                          <h3 className="text-md font-semibold text-slate-800 dark:text-slate-200">Historique des postes</h3>
                          <Button
                            type="button"
                            onClick={() => {
                              const newWorkRecord = {
                                ...form?.workRecord,
                                jobHistory: [
                                  ...(form?.workRecord?.jobHistory || []),
                                  { company: '', position: '', startDate: '', endDate: '', description: '' }
                                ]
                              };
                              handleChange('workRecord', newWorkRecord);
                            }}
                            size="sm"
                            className="h-8 text-white"
                            style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}
                          >
                            <Plus className="h-4 w-4 mr-1" />
                            Ajouter poste
                          </Button>
                        </div>
                        {(form?.workRecord?.jobHistory && form.workRecord.jobHistory.length > 0) ? (
                          <div className="border rounded-lg overflow-hidden">
                            <Table>
                              <TableHeader>
                                <TableRow className="bg-slate-50 dark:bg-slate-800">
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Entreprise</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Poste</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date début</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300">Date fin</TableHead>
                                  <TableHead className="font-semibold text-slate-700 dark:text-slate-300 w-20">Actions</TableHead>
                                </TableRow>
                              </TableHeader>
                              <TableBody>
                                {form.workRecord.jobHistory.map((job: any, idx: number) => (
                                  <TableRow key={idx} className="hover:bg-slate-50/50 dark:hover:bg-slate-800/50">
                                    <TableCell className="p-2">
                                      <input
                                        placeholder="Nom de l'entreprise"
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={job.company || ''}
                                        onChange={e => {
                                          const updated = [...(form.workRecord?.jobHistory || [])];
                                          updated[idx] = { ...job, company: e.target.value };
                                          const newWorkRecord = {
                                            ...form?.workRecord,
                                            jobHistory: updated
                                          };
                                          handleChange('workRecord', newWorkRecord);
                                        }}
                                      />
                                    </TableCell>
                                    <TableCell className="p-2">
                                      <input
                                        placeholder="Titre du poste"
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={job.position || ''}
                                        onChange={e => {
                                          const updated = [...(form.workRecord?.jobHistory || [])];
                                          updated[idx] = { ...job, position: e.target.value };
                                          const newWorkRecord = {
                                            ...form?.workRecord,
                                            jobHistory: updated
                                          };
                                          handleChange('workRecord', newWorkRecord);
                                        }}
                                      />
                                    </TableCell>
                                    <TableCell className="p-2">
                                      <input
                                        type="date"
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={job.startDate ? job.startDate.substring(0, 10) : ''}
                                        onChange={e => {
                                          const updated = [...(form.workRecord?.jobHistory || [])];
                                          updated[idx] = { ...job, startDate: e.target.value };
                                          const newWorkRecord = {
                                            ...form?.workRecord,
                                            jobHistory: updated
                                          };
                                          handleChange('workRecord', newWorkRecord);
                                        }}
                                      />
                                    </TableCell>
                                    <TableCell className="p-2">
                                      <input
                                        type="date"
                                        className="w-full p-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100"
                                        value={job.endDate ? job.endDate.substring(0, 10) : ''}
                                        onChange={e => {
                                          const updated = [...(form.workRecord?.jobHistory || [])];
                                          updated[idx] = { ...job, endDate: e.target.value };
                                          const newWorkRecord = {
                                            ...form?.workRecord,
                                            jobHistory: updated
                                          };
                                          handleChange('workRecord', newWorkRecord);
                                        }}
                                      />
                                    </TableCell>
                                    <TableCell className="p-2">
                                      <Button
                                        type="button"
                                        onClick={() => {
                                          const updated = (form.workRecord?.jobHistory || []).filter((_: any, i: number) => i !== idx);
                                          const newWorkRecord = {
                                            ...form?.workRecord,
                                            jobHistory: updated
                                          };
                                          handleChange('workRecord', newWorkRecord);
                                        }}
                                        size="sm"
                                        variant="outline"
                                        className="h-8 w-8 p-0 border-red-200 dark:border-red-800 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20"
                                      >
                                        <Trash2 className="h-4 w-4" />
                                      </Button>
                                    </TableCell>
                                  </TableRow>
                                ))}
                              </TableBody>
                            </Table>
                          </div>
                        ) : (
                          <div className="text-center py-8 text-slate-500 dark:text-slate-400 bg-slate-50 dark:bg-slate-800/50 rounded-lg border-2 border-dashed border-slate-200 dark:border-slate-700">
                            <div className="text-sm">Aucun historique de poste enregistré</div>
                            <div className="text-xs mt-1">Cliquez sur "Ajouter poste" pour commencer</div>
                          </div>
                        )}
                      </div>
                    </div>
                  </CollapsibleContent>
                </Collapsible>



                

                {/* Fichiers joints */}
                <Collapsible open={openSections.attachedFiles} onOpenChange={() => toggleSection('attachedFiles')}>
                  <CollapsibleTrigger className="flex items-center justify-between w-full p-4 rounded-lg bg-slate-100 dark:bg-slate-700 hover:bg-slate-200 dark:hover:bg-slate-600 transition-colors">
                    <span className="text-lg font-semibold text-slate-900 dark:text-slate-100">Fichiers joints</span>
                    {openSections.attachedFiles ? <ChevronDown className="h-5 w-5" /> : <ChevronRight className="h-5 w-5" />}
                  </CollapsibleTrigger>
                  <CollapsibleContent className="pt-4">
                    <div className="space-y-4">
                      {/* Modern File Upload Box */}
                      <div
                        className={`mb-4 border-2 border-dashed rounded-lg p-6 flex flex-col items-center justify-center cursor-pointer transition-colors ${dragActive ? 'border-blue-500 bg-blue-50 dark:bg-slate-700/40' : 'border-slate-300 dark:border-slate-600 bg-slate-100/60 dark:bg-slate-800/60'}`}
                        onClick={handleBoxClick}
                        onDragEnter={handleDrag}
                        onDragOver={handleDrag}
                        onDragLeave={handleDrag}
                        onDrop={handleDrop}
                        style={{ minHeight: 120 }}
                      >
                        <input
                          ref={fileInputRef}
                          type="file"
                          multiple
                          className="hidden"
                          onChange={e => handleFileSelect(e.target.files)}
                          accept=".pdf,.doc,.docx,.jpg,.jpeg,.png,.gif"
                        />
                        <div className="flex flex-col items-center gap-2">
                          <span className="text-lg font-medium text-slate-700 dark:text-slate-200">Déposez vos fichiers ici</span>
                          <span className="text-sm text-slate-500 dark:text-slate-400">ou <span className="underline text-blue-600 dark:text-blue-400">parcourez les fichiers</span></span>
                          <span className="text-xs text-slate-400 mt-1">(PDF, Word, JPG, PNG, GIF, max 10 Mo)</span>
                        </div>
                        {selectedFiles.length > 0 && (
                          <div className="mt-4 w-full">
                            <ul className="text-sm text-slate-700 dark:text-slate-200">
                              {selectedFiles.map((file, idx) => (
                                <li key={idx} className="flex items-center justify-between py-1 border-b border-slate-200 dark:border-slate-700 last:border-b-0">
                                  <span>{file.name}</span>
                                  <button type="button" className="ml-2 text-red-500 hover:text-red-700" onClick={() => removeSelectedFile(idx)} title="Supprimer">
                                    <Trash2 className="w-4 h-4" />
                                  </button>
                                </li>
                              ))}
                            </ul>
                          </div>
                        )}
                      </div>

  
                      {/* Additional context for the patch */}
                      <div className="flex items-center gap-4">
                        {/* Placeholder for additional buttons or actions */}
                      </div>
                      
                      {files.length > 0 && (
                        <div className="space-y-2">
                          <Label>Fichiers existants ({files.length})</Label>
                          {files.map((file, idx) => (
                            <div key={file.gridFsId || file.fileName || idx} className="flex items-center justify-between border rounded p-2">
                              <span className="text-sm">{file.fileName}</span>
                              <div className="flex gap-2">
                                <Button size="sm" variant="outline" onClick={async () => {
                                  try {
                                    const res = await medicalDocumentAPI.downloadFile(documentId, file.fileName)
                                    let contentType = res.headers['content-type'] || 'application/octet-stream'
                                    if (contentType === 'application/octet-stream') {
                                      const ext = file.fileName.toLowerCase().split('.').pop()
                                      switch (ext) {
                                        case 'pdf': contentType = 'application/pdf'; break
                                        case 'jpg': case 'jpeg': contentType = 'image/jpeg'; break
                                        case 'png': contentType = 'image/png'; break
                                        case 'gif': contentType = 'image/gif'; break
                                        case 'txt': contentType = 'text/plain'; break
                                        case 'docx': contentType = 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'; break
                                        case 'doc': contentType = 'application/msword'; break
                                        default: contentType = 'application/octet-stream'
                                      }
                                    }
                                    const blob = new Blob([res.data], { type: contentType })
                                    const url = URL.createObjectURL(blob)
                                    window.open(url, '_blank')
                                    setTimeout(() => URL.revokeObjectURL(url), 60_000)
                                  } catch (e) {
                                    alert('Erreur lors de l\'ouverture du fichier')
                                  }
                                }} className="border-slate-300 dark:border-slate-600">
                                  <Eye className="h-4 w-4 mr-1"/>Voir
                                </Button>
                                <Button size="sm" onClick={async () => {
                                  try {
                                    const res = await medicalDocumentAPI.downloadFile(documentId, file.fileName)
                                    let contentType = res.headers['content-type'] || 'application/octet-stream'
                                    const blob = new Blob([res.data], { type: contentType })
                                    const url = URL.createObjectURL(blob)
                                    const a = document.createElement('a')
                                    a.href = url
                                    a.download = file.fileName
                                    document.body.appendChild(a)
                                    a.click()
                                    a.remove()
                                    setTimeout(() => URL.revokeObjectURL(url), 60_000)
                                  } catch (e) {
                                    alert('Erreur lors du téléchargement du fichier')
                                  }
                                }} className="text-white" style={{ background: `linear-gradient(135deg, ${getThemeColor(500)}, ${getThemeColor(700)})` }}>
                                  <Download className="h-4 w-4 mr-1"/>Télécharger
                                </Button>
                                <Button 
                                  size="sm" 
                                  variant="outline" 
                                  className="border-red-300 dark:border-red-600 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-900/20"
                                  onClick={() => handleDeleteSingleFile(file)}
                                >
                                  <Trash2 className="h-4 w-4 mr-1"/>Supprimer
                                </Button>
                              </div>
                            </div>
                          ))}
                        </div>
                      )}
                    </div>
                  </CollapsibleContent>
                </Collapsible>
              </>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
