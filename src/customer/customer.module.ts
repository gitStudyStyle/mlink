import { Module } from '@nestjs/common';
import { CustomerService } from './customer.service';
import { CustomerController } from './customer.controller';
import { CustomerRepository } from './customer.repository';
import { CommonModule } from 'src/common/common.module';
import { ApiModule } from 'src/api/api.module';

@Module({
  imports: [CommonModule, ApiModule],
  controllers: [CustomerController],
  providers: [CustomerService, CustomerRepository],
})
export class CustomerModule {}
