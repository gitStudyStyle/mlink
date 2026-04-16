import { Module } from '@nestjs/common';
import { MenuController } from './menu.controller';
import { MenuService } from './menu.service';
import { CommonModule } from 'src/common/common.module';
import { MenuReository } from './menu.repository';
import { ApiModule } from 'src/api/api.module';

@Module({
  imports:[CommonModule,ApiModule],
  controllers: [MenuController],
  providers: [MenuService,MenuReository],
  exports:[MenuService]
})
export class MenuModule {}
