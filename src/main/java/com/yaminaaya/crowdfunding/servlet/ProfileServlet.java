package com.yaminaaya.crowdfunding.servlet;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;
import com.yaminaaya.crowdfunding.util.PasswordUtil;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import javax.imageio.ImageIO;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = ProfileServlet.MAX_PROFILE_PHOTO_SIZE_BYTES,
        maxRequestSize = ProfileServlet.MAX_PROFILE_UPLOAD_REQUEST_SIZE_BYTES
)
public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int MAX_PROFILE_PHOTO_SIZE_BYTES = 5 * 1024 * 1024;
    private static final int MAX_PROFILE_UPLOAD_REQUEST_SIZE_BYTES = 6 * 1024 * 1024;
    private static final String DEFAULT_UPLOADS_RELATIVE_DIR = "/uploads/profile";
    private static final List<String> ALLOWED_PROFILE_PHOTO_EXTENSIONS = List.of("jpg", "jpeg", "png", "gif", "webp");

    private final UserProfileDao userProfileDao = new UserProfileDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return;
            }

            boolean editMode = "1".equals(request.getParameter("edit"));
            request.setAttribute("profile", profile);
            request.setAttribute("editMode", editMode);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load profile", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!CsrfTokenUtil.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        if (!"1".equals(request.getParameter("editMode"))) {
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String username = trim(request.getParameter("username"));
        String email = trim(request.getParameter("email"));
        String phoneNumber = trim(request.getParameter("phoneNumber"));
        String address = trim(request.getParameter("address"));
        String bio = trim(request.getParameter("bio"));
        
        String preferredCurrency = trim(request.getParameter("preferredCurrency"));
        if (preferredCurrency == null || preferredCurrency.isEmpty() ||
            !java.util.Set.of("AUTO","DZD","USD","EUR","GBP").contains(preferredCurrency)) {
            preferredCurrency = "AUTO";
        }
        
        
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmNewPassword = request.getParameter("confirmNewPassword");
        Part photoFilePart = request.getPart("photoFile");

        List<String> errors = validateForm(username, email, phoneNumber, address, bio, photoFilePart,
                oldPassword, newPassword, confirmNewPassword);

        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return;
            }

            if (!errors.isEmpty()) {
            	applyEditableFields(profile, username, email, phoneNumber, address, bio, preferredCurrency);
                request.setAttribute("errors", errors);
                request.setAttribute("profile", profile);
                request.setAttribute("editMode", true);
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
                request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
                return;
            }

            if (userProfileDao.usernameExistsForAnotherUser(username, userId)) {
                errors.add("Username is already taken.");
            }
            if (userProfileDao.emailExistsForAnotherUser(email == null ? null : email.trim().toLowerCase(), userId)) {
                errors.add("Email is already in use.");
            }
            if (!InputValidator.isBlank(newPassword) && !PasswordUtil.verifyPassword(oldPassword, profile.getPasswordHash())) {
                errors.add("Old password is incorrect.");
            }
            if (!errors.isEmpty()) {
            	applyEditableFields(profile, username, email, phoneNumber, address, bio, preferredCurrency);
                request.setAttribute("errors", errors);
                request.setAttribute("profile", profile);
                request.setAttribute("editMode", true);
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
                request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
                return;
            }

            applyEditableFields(profile, username, email, phoneNumber, address, bio, preferredCurrency);
            if (hasUploadedPhoto(photoFilePart)) {
                String storedPhotoPath = saveProfilePhoto(photoFilePart, userId, profile.getPhotoPath());
                profile.setPhotoPath(storedPhotoPath);
            }

            userProfileDao.updateProfile(profile);
            if (!InputValidator.isBlank(newPassword)) {
                userProfileDao.updatePasswordHash(userId, PasswordUtil.hashPassword(newPassword));
            }

            
            
            HttpSession sessionToUpdate = request.getSession(false);
            if (sessionToUpdate != null) {
                sessionToUpdate.setAttribute("preferredCurrency", profile.getPreferredCurrency());
            }
            response.sendRedirect(request.getContextPath() + "/profile?updated=1");
        } catch (SQLException ex) {
            throw new ServletException("Unable to update profile", ex);
        }
    }

    private List<String> validateForm(String username, String email, String phoneNumber,
                                      String address, String bio, Part photoFilePart,
                                      String oldPassword, String newPassword, String confirmNewPassword) {
        List<String> errors = new ArrayList<>();

        if (!InputValidator.isValidUsername(username)) {
            errors.add("Username is required and must be between 3 and 50 characters.");
        }
        if (!InputValidator.isValidEmail(email)) {
            errors.add("A valid email is required.");
        }
        if (!InputValidator.isValidPhone(phoneNumber)) {
            errors.add("Phone number format is invalid.");
        }
        if (!InputValidator.isValidAddress(address)) {
            errors.add("Address must be less than 255 characters.");
        }
        if (!InputValidator.isValidBio(bio)) {
            errors.add("Bio must be less than 2000 characters.");
        }
        if (hasUploadedPhoto(photoFilePart)) {
            if (photoFilePart.getSize() > MAX_PROFILE_PHOTO_SIZE_BYTES) {
                errors.add("Profile photo must be 5 MB or smaller.");
            }
            String extension = extractAndValidatePhotoExtension(photoFilePart.getSubmittedFileName());
            if (extension == null) {
                errors.add("Profile photo must be JPG, PNG, GIF, or WEBP.");
            }
            String contentType = photoFilePart.getContentType();
            if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
                errors.add("Uploaded profile photo must be an image file.");
            }
            try {
                if (!isDecodableImage(photoFilePart)) {
                    errors.add("Uploaded profile photo is not a valid image.");
                }
            } catch (IOException ex) {
                errors.add("Unable to read uploaded profile photo.");
            }
        }

        boolean hasOld = !InputValidator.isBlank(oldPassword);
        boolean hasNew = !InputValidator.isBlank(newPassword);
        boolean hasConfirm = !InputValidator.isBlank(confirmNewPassword);
        if (hasOld || hasNew || hasConfirm) {
            if (!hasOld) {
                errors.add("Old password is required to change password.");
            }
            if (!hasNew) {
                errors.add("New password is required.");
            }
            if (!hasConfirm) {
                errors.add("Confirm new password is required.");
            }
            if (hasNew && !InputValidator.isStrongPassword(newPassword)) {
                errors.add("New password must be at least 10 characters and contain upper, lower, digit and symbol.");
            }
            if (hasNew && hasConfirm && !newPassword.equals(confirmNewPassword)) {
                errors.add("New password confirmation does not match.");
            }
        }
        return errors;
    }

    private Long getAuthenticatedUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        Object rawUserId = session.getAttribute("userId");
        if (rawUserId instanceof Long) {
            return (Long) rawUserId;
        }
        if (rawUserId instanceof Integer) {
            return ((Integer) rawUserId).longValue();
        }
        if (rawUserId instanceof String) {
            try {
                return Long.parseLong((String) rawUserId);
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private void applyEditableFields(UserProfileBean profile, String username, String email, String phoneNumber,
                                     String address, String bio, String preferredCurrency) {
        profile.setUsername(username);
        profile.setEmail(email == null ? null : email.trim().toLowerCase());
        profile.setPhoneNumber(phoneNumber);
        profile.setAddress(address);
        profile.setBio(bio);
        
        profile.setPreferredCurrency(preferredCurrency); // ← nouveau
        
        
    }

    private boolean hasUploadedPhoto(Part photoFilePart) {
        return photoFilePart != null
                && photoFilePart.getSize() > 0
                && !InputValidator.isBlank(photoFilePart.getSubmittedFileName());
    }

    private String saveProfilePhoto(Part photoFilePart, long userId, String currentPhotoPath) throws IOException, ServletException {
        String extension = extractAndValidatePhotoExtension(photoFilePart.getSubmittedFileName());
        if (extension == null) {
            throw new ServletException("Invalid profile photo extension.");
        }

        String uploadsRelativeDir = getUploadsRelativeDir();
        String uploadsAbsoluteDir = getServletContext().getRealPath(uploadsRelativeDir);
        if (uploadsAbsoluteDir == null) {
            throw new ServletException("Server cannot resolve upload directory.");
        }

        Path uploadDirectory = new File(uploadsAbsoluteDir).toPath();
        Files.createDirectories(uploadDirectory);

        String fileName = "user-" + userId + "-" + UUID.randomUUID() + "." + extension;
        Path targetPath = uploadDirectory.resolve(fileName).normalize();
        if (!targetPath.startsWith(uploadDirectory)) {
            throw new ServletException("Invalid upload target path.");
        }

        try (InputStream inputStream = photoFilePart.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }

        deleteOldUploadedPhoto(currentPhotoPath, uploadDirectory, uploadsRelativeDir);
        return uploadsRelativeDir + "/" + fileName;
    }

    private String extractAndValidatePhotoExtension(String fileName) {
        if (InputValidator.isBlank(fileName)) {
            return null;
        }
        String cleanName = new File(fileName).getName();
        int dotIndex = cleanName.lastIndexOf('.');
        if (dotIndex <= 0 || dotIndex == cleanName.length() - 1) {
            return null;
        }
        String extension = cleanName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_PROFILE_PHOTO_EXTENSIONS.contains(extension)) {
            return null;
        }
        return extension;
    }

    private boolean isDecodableImage(Part photoFilePart) throws IOException {
        try (InputStream inputStream = photoFilePart.getInputStream()) {
            BufferedImage image = ImageIO.read(inputStream);
            return image != null;
        }
    }

    private String getUploadsRelativeDir() {
        String configured = getServletContext().getInitParameter("profileUploadsDir");
        if (InputValidator.isBlank(configured)) {
            return DEFAULT_UPLOADS_RELATIVE_DIR;
        }
        String trimmed = configured.trim();
        if (!trimmed.startsWith("/")) {
            trimmed = "/" + trimmed;
        }
        return trimmed;
    }

    private void deleteOldUploadedPhoto(String currentPhotoPath, Path uploadDirectory, String uploadsRelativeDir) {
        String uploadsPrefix = uploadsRelativeDir + "/";
        if (InputValidator.isBlank(currentPhotoPath) || !currentPhotoPath.startsWith(uploadsPrefix)) {
            return;
        }
        String relativeName = currentPhotoPath.substring(uploadsPrefix.length());
        if (InputValidator.isBlank(relativeName)) {
            return;
        }
        Path oldPath = uploadDirectory.resolve(relativeName).normalize();
        if (!oldPath.startsWith(uploadDirectory)) {
            return;
        }
        try {
            Files.deleteIfExists(oldPath);
        } catch (IOException ignored) {
            // Ignore cleanup failure to avoid blocking profile updates.
        }
    }
}
