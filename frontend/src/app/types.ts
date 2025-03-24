export interface Training {
    id: number;
    active: boolean;
    name: string;
    description: string;
    bannerBase64?: string;
    bannerPath?: string;
    modules?: ModuleDTO[]
}

export interface ModuleDTO {
    id: number;
    name: string;
    description: string;
    active: boolean;
    trainingID: number;
    components?: ComponentDTO[]
}

export interface ComponentDTO {
    id: number;
    active: boolean;
    text?: string;
    imagePath?: string;
    videoPath?: string
    moduleId: number;
    
    mediaType: string|null;
    base64Media: string|null;
}

export interface ConfirmResult {
    confirmed: boolean;
    id?: number;
}
