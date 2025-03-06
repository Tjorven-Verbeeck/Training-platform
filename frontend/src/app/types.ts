export interface Training {
    id: number;
    active: boolean;
    name: string;
    description: string;
    bannerPath?: string;
    modules?: ModuleDTO[]
}

export interface ModuleDTO {
    id: number;
    name: string;
    description: string;
    active: boolean;
    trainingId: number;
    components?: ComponentDTO[]
}

export interface ComponentDTO {
    id: number;
    active: boolean;
    text?: boolean;
    imagePath?: string;
    videoPath?: string
    componentId: number;
}

export interface ConfirmResult {
    confirmed: boolean;
    id?: number;
}
