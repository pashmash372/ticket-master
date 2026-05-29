for svc in event-management-service seats-allocation-service booking-service payment-service razorpay-stub; do
  mkdir -p "$svc/src/main/java/com/ticketmaster/${svc//-/}" \
           "$svc/src/main/resources/db/migration" \
           "$svc/src/test/java"
done