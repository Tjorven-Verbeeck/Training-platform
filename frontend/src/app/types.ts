export interface Training {
    id: number;
    active: boolean;
    name: string;
    description: string;
    bannerPath?: string;
    modules?: Module[]
}

export interface Module {
    id: number;
    name: string;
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
