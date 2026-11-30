package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;

    public VehicleService(CustomerRepository c, VehicleRepository v) {
        customers = c;
        vehicles = v;
    }

    @Transactional
    public Customer registerCustomer(CustomerRequest r) {
        return customers.save(new Customer(r.fullName(), r.email(), r.phone()));
    }

    @Transactional
    public Vehicle registerVehicle(Long id, VehicleRequest r) {
        Customer c = customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        return vehicles.save(new Vehicle(r.plateNumber(), r.brand(), r.model(), r.productionYear(), c));
    }

    public List<Vehicle> getCustomerVehicles(Long id) {
        return vehicles.findByCustomerId(id);
    }
}