# Include from an existing Android 11 product definition.
PRODUCT_PACKAGES += WaterHome
PRODUCT_COPY_FILES += \
    vendor/water/home/water-home.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/preferred-apps/water-home.xml
