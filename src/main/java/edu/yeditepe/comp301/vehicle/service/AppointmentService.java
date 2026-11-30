package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.exception.InsufficientStockException;
import edu.yeditepe.comp301.vehicle.exception.ResourceNotFoundException;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    @Transactional
    public ServiceAppointment createAppointment(AppointmentRequest req) {
        Customer customer = customers.findById(req.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + req.customerId()));

        Vehicle vehicle = vehicles.findById(req.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + req.vehicleId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Vehicle " + req.vehicleId() + " does not belong to customer " + req.customerId());
        }

        ServiceAppointment appointment = new ServiceAppointment(req.appointmentDate(), "SCHEDULED", customer, vehicle);
        BigDecimal totalCost = BigDecimal.ZERO;

        for (AppointmentRequest.ItemRequest itemReq : req.items()) {
            PartsInventoryClient.PartResponse part = inventory.getPart(itemReq.partId());
            PartsInventoryClient.AvailabilityResponse availability = inventory.checkAvailability(itemReq.partId(), itemReq.quantity());

            if (availability == null || !availability.available()) {
                int availableQty = (availability != null) ? availability.availableQuantity() : 0;
                throw new InsufficientStockException(
                        "Insufficient stock for part " + itemReq.partId() + " (requested: " + itemReq.quantity() + ", available: " + availableQty + ")"
                );
            }

            BigDecimal lineTotal = part.unitPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));
            totalCost = totalCost.add(lineTotal);

            AppointmentItem item = new AppointmentItem(
                    itemReq.description(),
                    itemReq.partId(),
                    itemReq.quantity(),
                    part.unitPrice()
            );
            appointment.addItem(item);
        }

        appointment.setEstimatedTotal(totalCost);
        return appointments.save(appointment);
    }

    public ServiceAppointment getAppointment(Long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }
}