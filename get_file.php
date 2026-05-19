<?php
$type = $_GET['type'] ?? '';
$id = $_GET['id'] ?? '';

if ($type === 'photo') {
    $path = __DIR__ . "/uploads/photos/student_$id.jpg";
    if (file_exists($path)) {
        header("Content-Type: image/jpeg");
        readfile($path);
        exit;
    }
}

if ($type === 'cv') {
    include "config.php";
    $result = mysqli_query($connect, "SELECT cv_file FROM mahasiswa WHERE id='$id'");
    $row = mysqli_fetch_assoc($result);
    if ($row && $row['cv_file']) {
        $path = __DIR__ . "/uploads/cv/" . $row['cv_file'];
        if (file_exists($path)) {
            $ext = pathinfo($path, PATHINFO_EXTENSION);
            $mime = $ext === 'pdf' ? 'application/pdf' : 'application/vnd.openxmlformats-officedocument.wordprocessingml.document';
            header("Content-Type: $mime");
            header("Content-Disposition: inline; filename=\"" . $row['cv_file'] . "\"");
            readfile($path);
            exit;
        }
    }
}

header("HTTP/1.0 404 Not Found");
echo "File not found";
?>
