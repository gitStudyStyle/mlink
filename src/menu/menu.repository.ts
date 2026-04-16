import { Injectable } from "@nestjs/common";
import { ConfigService } from "@nestjs/config";
import { LogService } from "src/common/util/log.service";
import { level } from "winston";

@Injectable()
export class MenuReository {
    constructor(
        private readonly logService:LogService,
        private readonly configService:ConfigService
    ){}

    
}