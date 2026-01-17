// user drop down menu
function toggleUserMenu(e) {
  e.stopPropagation();
  const dropdown = e.currentTarget.closest('.user-dropdown');
  dropdown.classList.toggle('open');
}

// close when clicking outside
document.addEventListener('click', function () {
  document.querySelectorAll('.user-dropdown.open')
    .forEach(d => d.classList.remove('open'));
});


// filter drop down
function toggleFilter(header) {
  const parent = header.closest('.filter-dropdown');
  parent.classList.toggle('open');
}



/* ============================================
   CUSTOM VALIDATION METHODS
   ============================================ */

jQuery.validator.addMethod('lettersonly', function(value, element) {
    return /^[^-\s][a-zA-Z_\s-]+$/.test(value);
});

jQuery.validator.addMethod('space', function(value, element) {
    return /^[^-\s]+$/.test(value);
});

jQuery.validator.addMethod('all', function(value, element) {
    return /^[a-zA-Z0-9\s,.\-#\/]+$/.test(value) && value.trim().length >= 5;
});

jQuery.validator.addMethod('numericOnly', function(value, element) {
    return /^[0-9]+$/.test(value);
});

/* ============================================
   FORM VALIDATION SETUP
   ============================================ */
$(function() {
    // User Register Validation
    var $userRegister = $("#userRegister");
    if ($userRegister.length) {
        $userRegister.validate({
            rules: {
                userName: {
                    required: true,
                    lettersonly: true
                },
                email: {
                    required: true,
                    space: true,
                    email: true
                },
                mobileNo: {
                    required: true,
                    space: true,
                    numericOnly: true,
                    minlength: 10,
                    maxlength: 12
                },
                password: {
                    required: true,
                    space: true,
                    minlength: 6
                },
                cpassword: {
                    required: true,
                    space: true,
                    equalTo: '#pass'
                },
                address: {
                    required: true,
                    all: true
                },
                city: {
                    required: true,
                    space: true
                },
                state: {
                    required: true
                },
                pincode: {
                    required: true,
                    space: true,
                    numericOnly: true
                },
                file: {
                    required: false
                }
                // here i change the require of files is flasse, then the register image not require, , this can be edit in the feature
            },
            messages: {
                userName: {
                    required: '👤 Name is required',
                    lettersonly: '⚠️ Invalid name format'
                },
                email: {
                    required: '📧 Email is required',
                    space: '❌ Space not allowed',
                    email: '❌ Invalid email format'
                },
                mobileNo: {
                    required: '📱 Mobile number is required',
                    space: '❌ Space not allowed',
                    numericOnly: '❌ Invalid mobile number',
                    minlength: '📏 Minimum 10 digits',
                    maxlength: '📏 Maximum 12 digits'
                },
                password: {
                    required: '🔒 Password is required',
                    space: '❌ Space not allowed',
                    minlength: '🔒 Minimum 6 characters'
                },
                cpassword: {
                    required: '🔒 Confirm password is required',
                    space: '❌ Space not allowed',
                    equalTo: '❌ Passwords do not match'
                },
                address: {
                    required: '📍 Address is required',
                    all: '⚠️ Address must be at least 5 characters (letters, numbers, spaces, commas, periods, hyphens, #)'
                },
                city: {
                    required: '🏙️ City is required',
                    space: '❌ Space not allowed'
                },
                state: {
                    required: '📍 State is required'
                },
                pincode: {
                    required: '📮 Pincode is required',
                    space: '❌ Space not allowed',
                    numericOnly: '❌ Invalid pincode'
                },
                file: {
                    required: '🖼️ Profile image is required'
                }
            },
            errorPlacement: function(error, element) {
                error.addClass('error small text-danger fw-bold d-block mt-1');
                element.closest('.form-group').append(error);
            },
            highlight: function(element) {
                $(element).addClass('is-invalid').removeClass('is-valid');
            },
            unhighlight: function(element) {
                $(element).removeClass('is-invalid').addClass('is-valid');
            }
        });
    }

    // Reset Password Validation
    var $resetPassword = $("#resetPassword");
    if ($resetPassword.length) {
        $resetPassword.validate({
            rules: {
                password: {
                    required: true,
                    space: true,
                    minlength: 6
                },
                cpassword: {
                    required: true,
                    space: true,
                    equalTo: '#pass1'
                }
            },
            messages: {
                password: {
                    required: '🔒 Password is required',
                    space: '❌ Space not allowed',
                    minlength: '🔒 Minimum 6 characters'
                },
                cpassword: {
                    required: '🔒 Confirm password is required',
                    space: '❌ Space not allowed',
                    equalTo: '❌ Passwords do not match'
                }
            },
            errorPlacement: function(error, element) {
                error.addClass('error small');
                element.closest('.form-group').append(error);
            },
            highlight: function(element) {
                $(element).addClass('is-invalid');
            },
            unhighlight: function(element) {
                $(element).removeClass('is-invalid');
            }
        });
    }
});

/* ============================================
   UTILITY FUNCTIONS
   ============================================ */

// Add fade-in animation to elements on page load
$(document).ready(function() {
    // Animate cards on load
    $('.card').each(function(index) {
        $(this).css('animation-delay', (index * 0.1) + 's').addClass('fade-in-up');
    });

    // Smooth scroll for anchor links
    $('a[href^="#"]').on('click', function(e) {
        e.preventDefault();
        var target = $(this.getAttribute('href'));
        if(target.length) {
            $('html, body').stop().animate({
                scrollTop: target.offset().top - 100
            }, 1000);
        }
    });

    // Image preview before upload
    $('#file').on('change', function() {
        var file = this.files[0];
        if (file) {
            var reader = new FileReader();
            reader.onload = function(e) {
                var preview = '<img src="' + e.target.result + '" alt="Preview" style="max-width: 100px; margin-top: 10px; border-radius: 8px;">';
                $('#imagePreview').html(preview);
            };
            reader.readAsDataURL(file);
        }
    });
    
    // Remove width animation on search input focus (search box stays fixed width)
    // This prevents shifting of cart and username when the search box is focused
});

/* ============================================
   NOTIFICATION FUNCTIONS
   ============================================ */
function showSuccessMessage(message) {
    var alertHtml = '<div class="alert alert-success alert-dismissible fade show" role="alert">' +
        '✅ ' + message +
        '<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>' +
        '</div>';
    $('body').prepend(alertHtml);
    setTimeout(function() {
        $('.alert').fadeOut('slow', function() {
            $(this).remove();
        });
    }, 3000);
}

function showErrorMessage(message) {
    var alertHtml = '<div class="alert alert-danger alert-dismissible fade show" role="alert">' +
        '❌ ' + message +
        '<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>' +
        '</div>';
    $('body').prepend(alertHtml);
    setTimeout(function() {
        $('.alert').fadeOut('slow', function() {
            $(this).remove();
        });
    }, 3000);
}

//here we write the code for swapping the main product image with the thumbnail image when clicked

$(document).ready(function(){
    console.log("Document ready - Initializing image gallery");
    
    var MainImg = document.getElementById("mainProductImage");
    var smallimg = document.getElementsByClassName("product-thumb");
    
    console.log("Main Image element:", MainImg);
    console.log("Number of thumbnails found:", smallimg.length);

    // Handle image swapping for all available thumbnails (handles 1-4 images)
    if(MainImg && smallimg.length > 0){
        for(var i=0; i<smallimg.length; i++){
            (function(index){
                smallimg[index].onclick = function(e){
                    e.preventDefault();
                    console.log("Thumbnail clicked, index:", index, "Image src:", this.src);
                    MainImg.src = this.src;
                    console.log("Main image updated to:", MainImg.src);
                };
            })(i);
        }
        console.log("Image gallery initialized successfully");
    } else {
        console.warn("Image gallery not found or no thumbnails available");
    }
});


/* ============================================
   IMAGE GALLERY - FLIPKART STYLE IMAGE SWAPPING
   ============================================ */

// Trending products - Load More
var currentOffset = 12;
var isLoadingTrending = false;

function loadMoreTrendingProducts() {
    if (isLoadingTrending) return;
    isLoadingTrending = true;

    var btn = document.getElementById('loadMoreBtn');
    if (btn) {
        btn.disabled = true;
        btn.innerHTML = 'Loading...';
    }

    fetch('/api/trending-products?limit=12&offset=' + currentOffset)
        .then(function(response) { return response.json(); })
        .then(function(data) {
            if (data && data.length > 0) {
                var container = document.getElementById('trendingProductsContainer');
                data.forEach(function(product) {
                    var html = '<div class="col-4 col-sm-4 col-md-3 col-lg-2">' +
                        '<div class="card shadow-sm p-3 mb-4 bg-body-tertiary rounded border">' +
                        '<a href="/product/' + product.id + '" class="text-decoration-none">' +
                        '<div class="card-body text-center">' +
                        '<img src="'+ product.imageName +'" class="card-img-top" alt="' + (product.title || '') + '" width="65%" height="140px">' +
                        '<p class="text-center mt-3 mb-1 text-dark" style="font-family: Zalando Sans SemiExpanded, sans-serif;">' + (product.title || '') + '</p>' +
                        '<h6 style="font-family: Sans SemiExpanded, sans-serif;" class="text-success">From &#8377;' + (product.discountPrice != null ? product.discountPrice : product.price) + '</h6>' +
                        '</div></a></div></div>';
                    if (container) container.insertAdjacentHTML('beforeend', html);
                });
                currentOffset += 12;
                if (btn) {
                    btn.disabled = false;
                    btn.innerHTML = 'Load More';
                }
            } else {
                if (btn) {
                    btn.innerHTML = 'No More Products';
                    btn.disabled = true;
                }
            }
            isLoadingTrending = false;
        })
        .catch(function(error) {
            console.error('Error loading trending products:', error);
            if (btn) {
                btn.disabled = false;
                btn.innerHTML = 'Load More';
            }
            isLoadingTrending = false;
        });
}

// Bind the Load More button after DOM ready
document.addEventListener('DOMContentLoaded', function() {
    var btn = document.getElementById('loadMoreBtn');
    if (btn) {
        btn.addEventListener('click', loadMoreTrendingProducts);
    }
});

// controll the quantity of the buy_now

const unitPrice = parseFloat(document.getElementById("unitPrice").innerText);
// const deliveryFee = parseFloat(document.getElementById("deliveryFee").innerText);

const FREE_DELIVERY_LIMIT = 499;
const DELIVERY_CHARGE = 49;

function updateTotal() {
    const qty = parseInt(document.getElementById("qtyInput").value);
    const total = (unitPrice * qty);
   
    let deliveryFee=0;
    if (total<=FREE_DELIVERY_LIMIT){
        deliveryFee= DELIVERY_CHARGE;
    }
    // document.getElementById("deliveryFee").innerText = deliveryFee;
    document.getElementById("totalPrice").innerText = (total + deliveryFee).toFixed(2);
  }


   function increaseQty(maxStock) {
    const qtyInput = document.getElementById("qtyInput");
    let qty = parseInt(qtyInput.value);

    if (qty < maxStock) {
      qtyInput.value = qty + 1;
      updateTotal();
    }
  }

  function decreaseQty(maxStock) {
    const qtyInput = document.getElementById("qtyInput");
    let qty = parseInt(qtyInput.value);

    if (qty > 1) {
      qtyInput.value = qty - 1;
      updateTotal();
    }
  }

