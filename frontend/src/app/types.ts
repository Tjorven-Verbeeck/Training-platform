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
    components?: Component[]
}

export interface Component {
    id: number;
    text?: boolean;
    imagePath?: string;
    videoPath?: string
}

export interface ConfirmResult {
    confirmed: boolean;
    id?: number;
}
