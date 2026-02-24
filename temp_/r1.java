/*
Ecommerce System

CartService - managing the lifecycle of the cart

---------------------------------------------
PUT /api/v1/cart 

products
quantities
discountCode
deliveryLocation

----------------------------------------------

Workflow
- InventoryService - check the availability of the inventory
- PricingService - check the pricing and taxes
- DiscountingService - calculated discounted prices
- DeliveryService - check deliverability and calculate delivery charges
- Save the cart state

------------------------------------------

Non Functional Requirements

- Fault tolerant and resilient
- Extensible
*/

class Product {
    String id;
    String name;
    Double price;
    // other Metadata
}

class Location {
    String latitude;
    String longitude;
    String pincode;
    String city;
    // other metadata
}


abstract class CartHelper{
    CartHelper next;
    abstract public CartHelper next(){
    }
}

class InventoryHelper extends CartHelper{

    private InventoryService inventoryService;

    InventoryHelper(CartHelper nextHelper){
        this.next = nextHelper;
    }

    public CartHelper next(){
        return this.next;
    }

    public void checkInventory(Product product, Long quanitity){
        Long availableQty = inventoryService.findAvailableQty(product.getId());
        if(availableQty <= quanitity){
            throw new Exception("Sufficient qty not avaible");
        }
    }
}

class PricingHelper extends CartHelper{

    private PricingService pricingService;

    PricingHelper(CartHelper nextHelper){
        this.next = nextHelper;
    }
    public CartHelper next(){
        return this.next;
    }


    public Double checkPricing(Product product, Long quanitity){
        try{
            Double priceAfterTaxes = pricingService.checkPricing(product.getId(), quanitity);
            return priceAfterTaxes;
        } catch (Exception e){
            // log the exception and revert
        }
    }
}

class DiscountHelper extends CartHelper{

    private DiscountService discountService;

    DiscountHelper(CartHelper nextHelper){
        this.next = nextHelper;
    }

    public CartHelper next(){
        return this.next;
    }

    public Double checkDiscount(Product product, String discountCode){
        try{
            Double discountedAmount = discountService.checkDiscount(product.getId(), discountCode);
            return discountedAmount;
        } catch (Exception e){
            // log the exception and revert
        }

    }
}

class DeliveryHelper extends CartHelper{

    private DeliveryService deliveryService;

    DeliveryHelper(CartHelper nextHelper){
        this.next = nextHelper;
    }

    public CartHelper next(){
        return this.next;
    }

    public Double checkDeliveryAndCalculateDeliveryCharges(Product product, String pincode){
        try{
            return deliveryService.checkServiceablility(product.getId(), pincode);
        } catch (Exception e){
            // log the exception and revert
        }

    }
}

class CartHandler extends CartHelper {
    private CartService cartService;

    CartHandler(CartHelper nextHelper){
        this.next = nextHelper;
    }

    public CartHelper next(){
        return this.next;
    }

    public void saveToCart(Product product, Long qty){
        try{
             cartService.saveToCart(product.getId(), qty);
        } catch (Exception e){
            // log the exception and revert
        }

    }
}

class CartHandler {
    public void addToCart(Product product, Long quantity, String pincode, String discountCode) throws Exception {
        CartHelper cartHelper = new InventoryHelper(new PricingHelper(new DiscountHelper(new DeliveryHelper())));

        cartHelper.checkInventory(product, quantity);
        cartHelper.next();

        cartHelper.checkPricing(product, quantity);
        cartHelper.next();

        cartHelper.checkDiscount(product);
        cartHelper.next();


        cartHelper.checkDeliveryAndCalculateDeliveryCharges(product, pincode);
        cartHelper.next();

        cartHelper.saveToCart(product, quanitity);
    }
}





class Cart {
    private String id;
    private Map<Product, Long> productQuantity;

    Cart(){
        this.id = UUID.randomId.toString();
        this.productQuantity = new HashMap<>();
    }

    public void addToCart(Product product, Long quantity, String discountCode, String deliveryLocation){

    }

    // public void removeFromCart(Product product){

    // }
    // public void decrementProduct(Product product, Long toBeSubtractedQuantity){

    // }
};


/*
    Validation Engine
    Txn : A -> B
        Multiple validations
        Account Validation
    
    Non-functional:
    Extensible
*/

// A -> B -> C -> D -> E

abstract class ValidationEngine{

    ValidationEngine next;

    abstract public ValidationEngine next(){
    }

    abstract public void setNext(){

    }

    abstract public void validate(){

    }
}

class FirstValidation extends ValidationEngine {

    public FirstValidation(ValidationEngine next){
        this.next = next;
    }

    public ValidationEngine next(){
        return this.next;
    }

    public void setNext(ValidationEngine nextValidation){
        this.next = nextValidation;
    }

    public void validate(){

    }
}

class SecondValidation extends ValidationEngine {

    public SecondValidation(ValidationEngine next){
        this.next = next;
    }

    public ValidationEngine next(){
        return this.next;
    }

    public void setNext(ValidationEngine nextValidation){
        this.next = nextValidation;
    }

    public void validate(){

    }
}

class ThirdValidation extends ValidationEngine {

    public ThirdValidation(ValidationEngine next){
        this.next = next;
    }

    public ValidationEngine next(){
        return this.next;
    }

    public void setNext(ValidationEngine nextValidation){
        this.next = nextValidation;
    }

    public void validate(){

    }
}

enum ValidationEnums{
    FIRST_VALIDATION,
    SECOND_VALIDATION,
    THIRD_VALIDATION
}


class ValidationFactory {
    public ValidationEngine getValidationService(ValidationEnums validationEnum){
        switch (validationEnum){
            case FIRST_VALIDATION: return new FirstValidation();
            case SECOND_VALIDATION: return new SecondValidation();
            case THIRD_VALIDATION: return new ThirdValidation();
            default : null;
        }
    }
}


class ValidationController {

    public void validateRequest(...args){
        // Enums
        List<ValidationEnums> validationList; // from arguments in request
        ValidationFactory validationFactory = new ValidationFactory();

        ValidationEngine validationEngine = null;
        ValidationEngine prev = null;

        for(int i = 0; i < validationList.size(); i++){
            ValidationEnum validationEnum = validationList.get(i);
            ValidationEngine fetchedValidationEngine = validationFactory.getValidationService(validationEnum);

            if(validationEngine == null){
                valdationEngine = fetchedValidationEngine;
                prev = validationEngine;
            } else {
                prev.setNext(fetchedValidationEngine);
                prev = fetchedValidationEngine;
            }
        }

        // ValidationEngine validationEngine = new FirstValidation(new SecondValidation(new ThirdValidation()));

        while(validationEngine.next() != null){
            validationEngine.validate();
            validationEngine.next();
        }
    }
}

My Trip Details:
27th Oct: DEL to MAA Flight 6E434, Seat: 9A
27th Oct: RMM SF EXP (22661), Coach HA1/12
29th Oct: NZM CAPE EXP (12642), Coach: B2/35
30th Oct: TIRUKKURAL EXP (12641), Coach: A1/13
31st Oct: MAA to DEL Flight 6E 2761, Seat: 7A